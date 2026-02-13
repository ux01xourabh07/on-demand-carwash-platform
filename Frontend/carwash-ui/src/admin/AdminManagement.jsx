import React, { useEffect, useState } from 'react';
import { PencilIcon } from '@heroicons/react/24/outline';
import AdminAPI from '../api/adminApi';
import API from '../api/axios';
import dayjs from 'dayjs';
import { useToast } from '../components/Toast';

const AdminManagement = () => {
  const toast = useToast();
  const [admins, setAdmins] = useState([]);
  const [formData, setFormData] = useState({
    userName: '',
    fullName: '',
    password: '',
    email: '',
    phoneNumber: '',
    profileImageUrl: '',
  });
  const [selectedAdmin, setSelectedAdmin] = useState(null);
  const [isModalOpen, setModalOpen] = useState(false);
  const [fileName, setFileName] = useState('');
  const [imagePreview, setImagePreview] = useState(null);
  const [isChangingPassword, setIsChangingPassword] = useState(false);
  const [newPassword, setNewPassword] = useState('');

  const fetchAdmins = async () => {
    try {
      const res = await AdminAPI.get('/get/all/admins');
      setAdmins(res.data);
    } catch (err) {
      toast.error('Failed to load admins');
    }
  };

  const handleChangePassword = async () => {
    if (newPassword.length < 8) {
      toast.error('Password must be at least 8 characters.');
      return;
    }
    try {
      await API.put(`/auth/api/v1/admin/change/password/username/${formData.userName}/password/${newPassword}`);
      toast.success('Password changed successfully.');
      setIsChangingPassword(false);
      setNewPassword('');
    } catch (err) {
      toast.error('Failed to change password.');
    }
  };

  useEffect(() => {
    fetchAdmins();
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleImageUpload = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    setFileName(file.name);

    const reader = new FileReader();
    reader.onloadend = () => {
      setFormData((prev) => ({ ...prev, profileImageUrl: reader.result }));
      setImagePreview(reader.result);
    };
    reader.readAsDataURL(file);
  };

  const handleCreateOrUpdate = async () => {
    try {
      if (selectedAdmin) {
        await AdminAPI.put(`/admin/${selectedAdmin.username}/update`, {
          ...formData,
          role: selectedAdmin.role,
          active: selectedAdmin.active,
          id: selectedAdmin.id,
        });
        toast.success('Admin updated successfully');
      } else {
        await AdminAPI.post('/add/admin', formData);
        toast.success('Admin created successfully');
      }
      setModalOpen(false);
      setSelectedAdmin(null);
      setFormData({
        userName: '',
        fullName: '',
        password: '',
        email: '',
        phoneNumber: '',
        profileImageUrl: '',
      });
      fetchAdmins();
    } catch (err) {
      toast.error('Error submitting admin form');
    }
  };

  const toggleStatus = async (username) => {
    try {
      await AdminAPI.put(`/admin/${username}/toggle`);
      toast.success('Admin status updated');
      fetchAdmins();
    } catch (err) {
      toast.error('Failed to toggle admin status');
    }
  };

  const openEditModal = (admin) => {
    setSelectedAdmin(admin);
    setFormData({
      userName: admin.username,
      fullName: admin.fullName,
      password: admin.password || '',
      email: admin.email,
      phoneNumber: admin.phoneNumber,
      profileImageUrl: admin.profileImageUrl,
    });
    setImagePreview(admin.profileImageUrl);
    setModalOpen(true);
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h2 className="text-2xl font-bold text-gray-900">Admin Management</h2>
        <button
          onClick={() => setModalOpen(true)}
          className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
        >
          Create New Admin
        </button>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
        <div className="space-y-4">
          {admins.map((admin) => (
            <div
              key={admin.id}
              className="bg-gray-50 rounded-lg p-4 flex justify-between items-center border border-gray-100"
            >
              <div className="flex items-center space-x-6">
                <img
                  src={admin.profileImageUrl || '/default-avatar.png'}
                  alt={admin.fullName}
                  className="w-20 h-20 rounded-xl object-cover"
                />
                <div>
                  <h3 className="font-semibold text-gray-900">{admin.fullName}</h3>
                  <p className="text-gray-600">{admin.email}</p>
                  <p className="text-sm text-gray-500">Username: {admin.username}</p>
                  <p className="text-xs text-gray-400">Created: {dayjs(admin.createdAt).format('dddd, D MMM YYYY - h:mm A')}</p>
                  <p className="text-xs text-gray-400">Updated: {dayjs(admin.updatedAt).format('dddd, D MMM YYYY - h:mm A')}</p>
                </div>
              </div>
              <div className="flex items-center space-x-3">
                <button
                  onClick={() => openEditModal(admin)}
                  className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                  title="Edit"
                >
                  <PencilIcon className="w-5 h-5" />
                </button>
                <button
                  onClick={() => toggleStatus(admin.username)}
                  className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${
                    admin.active ? 'bg-green-600' : 'bg-gray-300'
                  }`}
                  title={admin.active ? 'Deactivate' : 'Activate'}
                >
                  <span
                    className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${
                      admin.active ? 'translate-x-6' : 'translate-x-1'
                    }`}
                  />
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {isModalOpen && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 w-full max-w-md max-h-[80vh] overflow-y-auto">
            <h3 className="text-xl font-semibold mb-4">
              {selectedAdmin ? 'Update Admin' : 'Create Admin'}
            </h3>

            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
                <input
                  type="text"
                  name="userName"
                  value={formData.userName}
                  onChange={handleChange}
                  disabled={!!selectedAdmin}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                <input
                  type="text"
                  name="fullName"
                  value={formData.fullName}
                  onChange={handleChange}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                <input
                  type="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                  required
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Phone Number</label>
                <input
                  type="tel"
                  name="phoneNumber"
                  value={formData.phoneNumber}
                  onChange={handleChange}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>

              {formData.userName && (
                <button
                  onClick={() => setIsChangingPassword(!isChangingPassword)}
                  className="w-full py-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors"
                >
                  Change Password
                </button>
              )}
              
              {isChangingPassword && (
                <>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">New Password</label>
                    <input
                      type="password"
                      value={newPassword}
                      onChange={(e) => setNewPassword(e.target.value)}
                      className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                    />
                  </div>
                  <button
                    onClick={handleChangePassword}
                    className="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition-colors"
                  >
                    Submit New Password
                  </button>
                </>
              )}

              <div>
                <label className="block w-full py-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors cursor-pointer text-center">
                  {fileName || 'Upload Profile Image'}
                  <input type="file" hidden accept="image/*" onChange={handleImageUpload} />
                </label>
              </div>
              
              {imagePreview && (
                <img src={imagePreview} alt="Preview" className="w-24 h-24 rounded-lg object-cover mx-auto" />
              )}

              <div className="flex space-x-3 pt-4">
                <button
                  onClick={handleCreateOrUpdate}
                  className="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition-colors"
                >
                  {selectedAdmin ? 'Update Admin' : 'Create Admin'}
                </button>
                <button
                  onClick={() => setModalOpen(false)}
                  className="flex-1 border border-gray-300 py-2 rounded-lg hover:bg-gray-50 transition-colors"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminManagement;