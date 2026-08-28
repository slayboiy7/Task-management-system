import { useEffect, useState } from 'react';
import { resolveApiUrl } from '../api';

const Avatar = ({ user, size = 36, className = '' }) => {
  const [imageFailed, setImageFailed] = useState(false);
  const imageUrl = resolveApiUrl(user?.avatarUrl);
  const initials = [user?.firstName, user?.lastName]
    .filter(Boolean)
    .map(name => name.charAt(0).toUpperCase())
    .join('')
    .slice(0, 2) || '?';

  useEffect(() => {
    setImageFailed(false);
  }, [imageUrl]);

  const style = { width: size, height: size, minWidth: size };

  if (imageUrl && !imageFailed) {
    return (
      <img
        className={`avatar avatar-image ${className}`.trim()}
        src={imageUrl}
        alt={`${user?.firstName || ''} ${user?.lastName || ''}`.trim() || 'User avatar'}
        style={style}
        onError={() => setImageFailed(true)}
      />
    );
  }

  return (
    <div className={`avatar avatar-fallback ${className}`.trim()} style={style} aria-hidden="true">
      {initials}
    </div>
  );
};

export default Avatar;
