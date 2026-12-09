import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import vm from "node:vm";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const html = fs.readFileSync(path.join(__dirname, "index.html"), "utf8");

function extractFirstScript(source) {
  const match = source.match(/<script>([\s\S]*?)<\/script>/);
  assert.ok(match, "Expected core <script> block in frontend/index.html");
  return match[1];
}

function createHarness({ initialToken = null, fetchImpl } = {}) {
  const storage = new Map();
  if (initialToken !== null) {
    storage.set("tf_token", initialToken);
  }

  const elements = new Map();
  const modals = [];
  const openDialogs = [];

  function makeElement(id) {
    if (elements.has(id)) return elements.get(id);
    let innerHtmlVal = "";
    const el = {
      id,
      style: {},
      value: "",
      disabled: false,
      textContent: "",
      children: [],
      classList: {
        classes: new Set(),
        add(c) { this.classes.add(c); },
        remove(c) { this.classes.delete(c); },
        toggle(c, force) {
          if (force === undefined) {
            this.classes.has(c) ? this.classes.delete(c) : this.classes.add(c);
          } else if (force) {
            this.classes.add(c);
          } else {
            this.classes.delete(c);
          }
        },
        contains(c) { return this.classes.has(c); }
      },
      set innerHTML(v) {
        innerHtmlVal = v;
        if (v === "") this.children = [];
      },
      get innerHTML() { return innerHtmlVal; },
      appendChild(child) {
        this.children.push(child);
        return child;
      },
      replaceChildren(...nodes) {
        this.children = nodes;
      },
      addEventListener() {},
      focus() {},
      remove() {}
    };
    elements.set(id, el);
    return el;
  }

  for (const id of [
    "confirm-modal-btn", "toast-container", "auth-alert", "app-screen", "auth-screen",
    "login-form", "register-form", "tab-login", "tab-register", "login-btn", "login-email",
    "login-password", "register-btn", "reg-name", "reg-email", "reg-password", "reg-role",
    "user-name-sm", "user-avatar-sm", "sidebar-user-name", "sidebar-user-email",
    "header-role-badge", "sidebar-nav-links", "notif-dropdown", "notif-count", "notif-list",
    "view-admin-dashboard", "view-teacher-dashboard", "view-student-dashboard",
    "view-tasks", "view-courses", "view-assignments", "view-calendar", "view-announcements",
    "view-users", "view-categories", "ann-title-input", "ann-content-input",
    "ann-priority-select", "ann-target-select", "announcement-modal", "tasks-list"
  ]) {
    makeElement(id);
  }

  const modal1 = { style: { display: "flex" } };
  const modal2 = { style: { display: "flex" } };
  modals.push(modal1, modal2);

  const dlg1 = {
    open: true,
    closedCount: 0,
    close() {
      this.open = false;
      this.closedCount++;
    }
  };
  openDialogs.push(dlg1);

  const document = {
    getElementById(id) {
      return makeElement(id);
    },
    createElement(tag) {
      const el = {
        tagName: tag.toUpperCase(),
        className: "",
        style: {},
        textContent: "",
        children: [],
        innerHTML: "",
        appendChild(c) { this.children.push(c); return c; },
        replaceChildren(...nodes) { this.children = nodes; },
        remove() {}
      };
      return el;
    },
    createTextNode(text) {
      return { nodeType: 3, textContent: text };
    },
    querySelectorAll(selector) {
      if (selector === ".modal-overlay") return modals;
      if (selector === "dialog[open]") return openDialogs.filter(d => d.open);
      if (selector === ".view-container") {
        return Array.from(elements.values()).filter(el => el.id.startsWith("view-"));
      }
      if (selector === ".nav-item") return [];
      return [];
    },
    querySelector() { return null; },
    addEventListener() {}
  };

  const localStorage = {
    getItem(k) { return storage.has(k) ? storage.get(k) : null; },
    setItem(k, v) { storage.set(k, String(v)); },
    removeItem(k) { storage.delete(k); }
  };

  const sandbox = {
    console,
    URL,
    Map,
    Set,
    Promise,
    Error,
    Number,
    String,
    Boolean,
    Array,
    Object,
    JSON,
    Date,
    parseInt,
    parseFloat,
    isNaN,
    setTimeout: () => 1,
    clearTimeout: () => {},
    window: { addEventListener() {}, location: { origin: "http://localhost:8081" } },
    document,
    localStorage,
    fetch: fetchImpl || (async () => ({ status: 200, ok: true, json: async () => ({}) }))
  };

  vm.createContext(sandbox);
  vm.runInContext(extractFirstScript(html), sandbox);
  // Expose `let` bindings into test inspection helpers via eval inside context
  sandbox.__getState = () => vm.runInContext(
    `({
      authToken,
      currentUser,
      currentView,
      allTasks,
      allCourses,
      allAssignments,
      allCategories,
      tempSubtasks,
      confirmCallback,
      pendingSubmissionsSize: pendingSubmissionsMap.size,
      classStudentsSize: classStudentsMap.size,
      currentClassStudentsCourseId,
      assignmentSubmissionsSize: assignmentSubmissionsMap.size,
      announcementsSize: announcementsMap.size,
      adminUsersSize: adminUsersMap.size,
      sessionExpiredHandled
    })`,
    sandbox
  );
  sandbox.__setState = (expr) => vm.runInContext(expr, sandbox);

  return { sandbox, elements, storage, modals, dlg1 };
}

test("401 on protected API route triggers session expiration and clears session cleanly", async () => {
  const { sandbox, elements, storage, modals, dlg1 } = createHarness({
    initialToken: "expired.jwt.token",
    fetchImpl: async () => ({
      status: 401,
      ok: false,
      json: async () => ({ status: 401, error: "Invalid or expired authentication token" })
    })
  });

  sandbox.__setState(`currentUser = { id: 1, name: "Student", role: "STUDENT" };`);
  elements.get("app-screen").style.display = "block";
  elements.get("auth-screen").style.display = "none";

  await assert.rejects(
    () => sandbox.api("GET", "/api/tasks"),
    err => err.status === 401 && err.handled === true
  );

  const state = sandbox.__getState();
  assert.equal(state.authToken, null);
  assert.equal(state.currentUser, null);
  assert.equal(storage.has("tf_token"), false);
  assert.equal(elements.get("app-screen").style.display, "none");
  assert.equal(elements.get("auth-screen").style.display, "flex");
  assert.equal(elements.get("auth-alert").style.display, "flex");
  assert.match(elements.get("auth-alert").children[1].textContent, /session has expired/i);
  assert.equal(elements.get("toast-container").children.length, 1);
  assert.equal(modals[0].style.display, "none");
  assert.equal(dlg1.open, false);
});

test("401 on /api/auth/login does NOT trigger session-expired logout", async () => {
  const { sandbox, elements } = createHarness({
    fetchImpl: async () => ({
      status: 401,
      ok: false,
      json: async () => ({ status: 401, error: "Invalid email or password" })
    })
  });

  elements.get("login-email").value = "student@taskflow.com";
  elements.get("login-password").value = "wrong";

  await sandbox.handleLogin({ preventDefault() {} });

  assert.equal(elements.get("auth-alert").style.display, "flex");
  assert.match(elements.get("auth-alert").children[1].textContent, /Invalid email or password/);
  assert.equal(elements.get("toast-container").children.length, 0);
  assert.equal(sandbox.__getState().sessionExpiredHandled, false);
});

test("403 shows permission-denied message without logging out or clearing token", async () => {
  const { sandbox, elements, storage } = createHarness({
    initialToken: "valid.student.jwt",
    fetchImpl: async () => ({
      status: 403,
      ok: false,
      json: async () => ({ status: 403, error: "Access denied" })
    })
  });

  sandbox.__setState(`currentUser = { id: 3, name: "Student", role: "STUDENT" };`);
  elements.get("app-screen").style.display = "block";
  elements.get("auth-screen").style.display = "none";

  await assert.rejects(
    () => sandbox.api("GET", "/api/admin/users"),
    err => err.status === 403 && err.message === "Access denied" && !err.handled
  );

  // Also verify loadAdminUsers handles 403 cleanly via toast without logout
  await sandbox.loadAdminUsers();

  const state = sandbox.__getState();
  assert.equal(state.authToken, "valid.student.jwt");
  assert.equal(storage.get("tf_token"), "valid.student.jwt");
  assert.equal(state.currentUser.role, "STUDENT");
  assert.equal(elements.get("app-screen").style.display, "block");
  assert.equal(elements.get("toast-container").children.length, 1);
  assert.match(elements.get("toast-container").children[0].children[1].textContent, /Access denied/);
});

test("Concurrent 401 responses trigger session expiration and alert exactly once", async () => {
  const { sandbox, elements } = createHarness({
    initialToken: "expired.jwt.token",
    fetchImpl: async () => ({
      status: 401,
      ok: false,
      json: async () => ({ status: 401, error: "Authentication required" })
    })
  });

  sandbox.__setState(`currentUser = { id: 2, name: "Teacher", role: "TEACHER" };`);

  await Promise.all([
    sandbox.loadTasks(),
    sandbox.loadCourses()
  ]);

  assert.equal(elements.get("toast-container").children.length, 1);
  assert.equal(elements.get("auth-screen").style.display, "flex");
  assert.equal(sandbox.__getState().sessionExpiredHandled, true);
});

test("navigateTo enforces role guards and redirects unauthorized users to permitted dashboard", () => {
  const { sandbox, elements } = createHarness({ initialToken: "valid.jwt" });

  sandbox.__setState(`currentUser = { id: 3, name: "Student", role: "STUDENT" };`);
  sandbox.navigateTo("users");
  assert.equal(sandbox.__getState().currentView, "student-dashboard");
  assert.equal(elements.get("view-users").classList.contains("active"), false);
  assert.equal(elements.get("view-student-dashboard").classList.contains("active"), true);
  assert.equal(elements.get("toast-container").children.length, 1);

  sandbox.navigateTo("teacher-dashboard");
  assert.equal(sandbox.__getState().currentView, "student-dashboard");

  sandbox.__setState(`currentUser = { id: 2, name: "Teacher", role: "TEACHER" };`);
  sandbox.navigateTo("categories");
  assert.equal(sandbox.__getState().currentView, "teacher-dashboard");

  sandbox.__setState(`currentUser = { id: 1, name: "Admin", role: "ADMIN" };`);
  sandbox.navigateTo("users");
  assert.equal(sandbox.__getState().currentView, "users");
  assert.equal(elements.get("view-users").classList.contains("active"), true);
});

test("logout closes dialogs/modals, resets notifications, and clears cached arrays and Maps", () => {
  const { sandbox, elements, storage, modals, dlg1 } = createHarness({
    initialToken: "active.jwt"
  });

  sandbox.__setState(`
    currentUser = { id: 1, name: "Admin", role: "ADMIN" };
    allTasks = [{ id: 1 }];
    allCourses = [{ id: 2 }];
    allAssignments = [{ id: 3 }];
    allCategories = [{ id: 4 }];
    tempSubtasks = [{ title: "s1" }];
    confirmCallback = () => {};
    pendingSubmissionsMap = new Map([[1, {}]]);
    classStudentsMap = new Map([[2, {}]]);
    currentClassStudentsCourseId = 10;
    assignmentSubmissionsMap = new Map([[3, {}]]);
    announcementsMap = new Map([[4, {}]]);
    adminUsersMap = new Map([[5, {}]]);
  `);
  elements.get("notif-count").textContent = "5";
  elements.get("notif-count").style.display = "flex";
  elements.get("notif-dropdown").style.display = "flex";

  sandbox.logout(true);

  const state = sandbox.__getState();
  assert.equal(state.authToken, null);
  assert.equal(state.currentUser, null);
  assert.equal(storage.has("tf_token"), false);
  assert.equal(state.allTasks.length, 0);
  assert.equal(state.allCourses.length, 0);
  assert.equal(state.allAssignments.length, 0);
  assert.equal(state.allCategories.length, 0);
  assert.equal(state.tempSubtasks.length, 0);
  assert.equal(state.confirmCallback, null);
  assert.equal(state.pendingSubmissionsSize, 0);
  assert.equal(state.classStudentsSize, 0);
  assert.equal(state.currentClassStudentsCourseId, null);
  assert.equal(state.assignmentSubmissionsSize, 0);
  assert.equal(state.announcementsSize, 0);
  assert.equal(state.adminUsersSize, 0);
  assert.equal(modals[0].style.display, "none");
  assert.equal(modals[1].style.display, "none");
  assert.equal(dlg1.open, false);
  assert.equal(elements.get("notif-dropdown").style.display, "none");
  assert.equal(elements.get("notif-count").style.display, "none");
  assert.equal(elements.get("notif-count").textContent, "0");
});

test("openAddAnnouncementModal catches 403 cleanly without throwing unhandled rejection", async () => {
  const { sandbox, elements } = createHarness({
    initialToken: "valid.student.jwt",
    fetchImpl: async () => ({
      status: 403,
      ok: false,
      json: async () => ({ status: 403, error: "Access denied" })
    })
  });

  sandbox.__setState(`currentUser = { id: 3, name: "Student", role: "STUDENT" };`);
  await sandbox.openAddAnnouncementModal();

  assert.notEqual(elements.get("announcement-modal").style.display, "flex");
  assert.equal(elements.get("toast-container").children.length, 1);
  assert.match(elements.get("toast-container").children[0].children[1].textContent, /Unable to load classes: Access denied/);
});
