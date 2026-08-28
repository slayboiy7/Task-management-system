import { useEffect, useState } from 'react';
import { deleteAvatar, updateProfile, uploadAvatar } from '../api';
import Avatar from './Avatar';
import { formatRole } from '../utils/formatRole';

const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];
const MAX_AVATAR_SIZE = 5 * 1024 * 1024;

const ProfileModal = ({ user, onClose, onUpdated }) => {
  const [firstName, setFirstName] = useState(user.firstName || '');
  const [lastName, setLastName] = useState(user.lastName || '');
  const [avatarFile, setAvatarFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState(null);
  const [removeAvatar, setRemoveAvatar] = useState(false);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => () => {
    if (previewUrl) URL.revokeObjectURL(previewUrl);
  }, [previewUrl]);

  const handleAvatarChange = (event) => {
    const file = event.target.files?.[0];
    setError('');

    if (!file) return;
    if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
      setError('Choose a JPEG, PNG, or WebP image.');
      event.target.value = '';
      return;
    }
    if (file.size > MAX_AVATAR_SIZE) {
      setError('The image must be 5 MB or smaller.');
      event.target.value = '';
      return;
    }

    setAvatarFile(file);
    setPreviewUrl(URL.createObjectURL(file));
    setRemoveAvatar(false);
  };

  const handleRemoveAvatar = () => {
    setAvatarFile(null);
    setPreviewUrl(null);
    setRemoveAvatar(true);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setSaving(true);

    try {
      let response = await updateProfile({ firstName, lastName });
      if (avatarFile) {
        response = await uploadAvatar(avatarFile);
      } else if (removeAvatar && user.avatarUrl) {
        response = await deleteAvatar();
      }
      onUpdated(response.data);
      onClose();
    } catch (err) {
      setError(err.response?.data?.detailedMessage || 'Could not update the profile.');
    } finally {
      setSaving(false);
    }
  };

  const previewUser = removeAvatar
    ? { ...user, firstName, lastName, avatarUrl: null }
    : { ...user, firstName, lastName };

  return (
    <div className="modal-overlay" onMouseDown={onClose}>
      <div className="modal-content profile-modal" onMouseDown={event => event.stopPropagation()}>
        <div className="profile-modal-header">
          <div>
            <h2>Edit profile</h2>
            <p>{user.email}</p>
          </div>
          <button type="button" className="modal-close" onClick={onClose} aria-label="Close">×</button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="avatar-editor">
            {previewUrl ? (
              <img className="avatar avatar-image avatar-preview" src={previewUrl} alt="New avatar preview" />
            ) : (
              <Avatar user={previewUser} size={88} />
            )}
            <div className="avatar-editor-actions">
              <label className="avatar-upload-button">
                Choose photo
                <input type="file" accept="image/jpeg,image/png,image/webp" onChange={handleAvatarChange} />
              </label>
              {(user.avatarUrl || avatarFile) && !removeAvatar && (
                <button type="button" className="avatar-remove-button" onClick={handleRemoveAvatar}>Remove</button>
              )}
              <span>JPEG, PNG or WebP, up to 5 MB</span>
            </div>
          </div>

          <div className="profile-name-fields">
            <div>
              <label htmlFor="profile-first-name">First name</label>
              <input
                id="profile-first-name"
                value={firstName}
                onChange={event => setFirstName(event.target.value)}
                maxLength={30}
                required
              />
            </div>
            <div>
              <label htmlFor="profile-last-name">Last name</label>
              <input
                id="profile-last-name"
                value={lastName}
                onChange={event => setLastName(event.target.value)}
                maxLength={30}
                required
              />
            </div>
          </div>

          <div className="profile-role-field">
            <label htmlFor="profile-role">Role</label>
            <input id="profile-role" value={formatRole(user.role)} readOnly />
          </div>

          {error && <div className="profile-error" role="alert">{error}</div>}

          <div className="profile-modal-actions">
            <button type="button" className="outline" onClick={onClose}>Cancel</button>
            <button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save changes'}</button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ProfileModal;
