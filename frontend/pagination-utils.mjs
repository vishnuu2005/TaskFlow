export function paginate(items, page = 1, pageSize = 10) {
  const safeSize = Math.max(1, pageSize);
  const totalItems = (items || []).length;
  const totalPages = Math.max(1, Math.ceil(totalItems / safeSize));
  const currentPage = Math.min(Math.max(1, page), totalPages);
  const start = (currentPage - 1) * safeSize;
  return {
    items: (items || []).slice(start, start + safeSize),
    currentPage,
    totalPages,
    totalItems,
  };
}
