export const formatRole = (role) => {
  if (!role) return '';

  return role
    .split('_')
    .map(word => word.charAt(0) + word.slice(1).toLowerCase())
    .join(' ');
};
