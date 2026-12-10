export function isValidEmail(email) {
  if (typeof email !== 'string') return false;
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim());
}

export function isStrongPassword(password) {
  return typeof password === 'string' && password.length >= 8 && password.length <= 72;
}
