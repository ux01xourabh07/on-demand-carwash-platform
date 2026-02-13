import React, { useEffect, useState } from 'react';
import { PencilIcon, EyeIcon } from '@heroicons/react/24/outline';
import AdminAPI from '../api/adminApi';
import API from '../api/axios';
import dayjs from 'dayjs';
import { useToast } from '../components/Toast';

const WasherManagement = () => {
  const toast = useToast();
  const [washers, setWashers] = useState([]);
  const [washerData, setWasherData] = useState({
    userName: '',
    fullName: '',
    password: '',
    email: '',
    phoneNumber: '',
    profileImageUrl: '',
  });
  const [imagePreview, setImagePreview] = useState(null);
  const [editingUsername, setEditingUsername] = useState(null);
  const [isChangingPassword, setIsChangingPassword] = useState(false);
  const [newPassword, setNewPassword] = useState('');
  const [selectedWasher, setSelectedWasher] = useState(null);
  const [isFormVisible, setIsFormVisible] = useState(false);

  const fetchWashers = async () => {
    try {
      const res = await AdminAPI.get('/washer');
      setWashers(res.data);
    } catch (err) {
      toast.error('Error fetching washers');
    }
  };

  const createOrUpdateWasher = async () => {
    const { userName, fullName, email, phoneNumber } = washerData;
    if (userName.length < 8) {
      toast.error('Username must be at least 8 characters.');
      return;
    }
    washerData.password = userName;
    if (!fullName) {
      toast.error('Full name is required.');
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      toast.error('Invalid email format.');
      return;
    }
    if (!/^\d{10}$/.test(phoneNumber)) {
      toast.error('Phone number must be 10 digits.');
      return;
    }

    try {
      if (editingUsername) {
        await AdminAPI.put(`/washer/${editingUsername}/update`, washerData);
        toast.success('Washer updated successfully');
      } else {
        await AdminAPI.post('/washer', washerData);
        toast.success('Washer created successfully');
      }
      fetchWashers();
      resetForm();
    } catch (err) {
      toast.error('Error saving washer');
    }
  };

  const resetForm = () => {
    setWasherData({
      userName: '',
      fullName: '',
      password: '',
      email: '',
      phoneNumber: '',
      profileImageUrl: '',
    });
    setEditingUsername(null);
    setImagePreview(null);
    setIsFormVisible(false);
  };

  const handleEdit = async (username) => {
    try {
      const res = await AdminAPI.get(`/washer/${username}`);
      setWasherData(res.data);
      setImagePreview(res.data.profileImageUrl);
      setEditingUsername(username);
      setIsFormVisible(true);
    } catch (err) {
      toast.error('Error fetching washer details');
    }
  };

  const handleToggleActive = async (username, isActive) => {
    try {
      const url = isActive ? `/washer/deactivate/${username}` : `/washer/activate/${username}`;
      await AdminAPI.put(url);
      toast.success(`Washer ${isActive ? 'deactivated' : 'activated'} successfully`);
      fetchWashers();
    } catch (err) {
      toast.error('Error toggling washer status');
    }
  };

  const handleImageUpload = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onloadend = () => {
      setWasherData({ ...washerData, profileImageUrl: reader.result });
      setImagePreview(reader.result);
    };
    reader.readAsDataURL(file);
  };

  const handleChangePassword = async () => {
    if (newPassword.length < 8) {
      toast.error('Password must be at least 8 characters.');
      return;
    }
    try {
      await API.put(`/auth/api/v1/admin/change/password/username/${editingUsername}/password/${newPassword}`);
      toast.success('Password changed successfully.');
      setIsChangingPassword(false);
      setNewPassword('');
    } catch (err) {
      toast.error('Failed to change password.');
    }
  };

  useEffect(() => {
    fetchWashers();
  }, []);

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h2 className="text-2xl font-bold text-gray-900">Washer Management</h2>
        {!isFormVisible && (
          <button
            onClick={() => setIsFormVisible(true)}
            className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
          >
            + Create New Washer
          </button>
        )}
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div className="px-6 py-4 border-b border-gray-200">
          <h3 className="text-lg font-semibold text-gray-900">All Washers</h3>
        </div>
        
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Username</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Email</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Phone</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Accepted Orders</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Rating</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {washers.map((washer) => (
                <tr key={washer.userName} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{washer.userName}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{washer.email}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{washer.phoneNumber}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900 text-center">{washer.orderIds.length}</td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                      washer.active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                    }`}>
                      {washer.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{washer.averageRating ?? 0}</td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="flex items-center space-x-2">
                      <button
                        onClick={() => handleEdit(washer.userName)}
                        className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                        title="Edit"
                      >
                        <PencilIcon className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => setSelectedWasher(washer)}
                        className="p-2 text-green-600 hover:bg-green-50 rounded-lg transition-colors"
                        title="View Profile"
                      >
                        <EyeIcon className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => handleToggleActive(washer.userName, washer.active)}
                        className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${
                          washer.active ? 'bg-green-600' : 'bg-gray-300'
                        }`}
                        title={washer.active ? 'Deactivate' : 'Activate'}
                      >
                        <span
                          className={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${
                            washer.active ? 'translate-x-6' : 'translate-x-1'
                          }`}
                        />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Create/Edit Form Modal */}
      {isFormVisible && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 w-full max-w-md max-h-[80vh] overflow-y-auto">
            <h3 className="text-xl font-semibold mb-4">
              {editingUsername ? 'Update Washer' : 'Create New Washer'}
            </h3>

            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
                <input
                  type="text"
                  value={washerData.userName}
                  onChange={(e) => setWasherData({ ...washerData, userName: e.target.value })}
                  disabled={!!editingUsername}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                <input
                  type="text"
                  value={washerData.fullName}
                  onChange={(e) => setWasherData({ ...washerData, fullName: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                <input
                  type="email"
                  value={washerData.email}
                  onChange={(e) => setWasherData({ ...washerData, email: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Phone Number</label>
                <input
                  type="tel"
                  value={washerData.phoneNumber}
                  onChange={(e) => setWasherData({ ...washerData, phoneNumber: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>

              {editingUsername && (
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
                  Upload Profile Image (Optional)
                  <input type="file" hidden accept="image/*" onChange={handleImageUpload} />
                </label>
              </div>
              
              {imagePreview && (
                <img src={imagePreview} alt="Preview" className="w-16 h-16 rounded-full object-cover mx-auto" />
              )}

              <div className="flex space-x-3 pt-4">
                <button
                  onClick={createOrUpdateWasher}
                  className="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition-colors"
                >
                  {editingUsername ? 'Update' : 'Create'} Washer
                </button>
                <button
                  onClick={resetForm}
                  className="flex-1 border border-gray-300 py-2 rounded-lg hover:bg-gray-50 transition-colors"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Washer Profile Modal */}
      {selectedWasher && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 w-full max-w-md">
            <h3 className="text-xl font-semibold mb-4">Washer Profile</h3>
            
            <div className="space-y-3">
              <div className="flex justify-center mb-4">
                <img
                  src={selectedWasher.profileImageUrl || 'https://via.placeholder.com/150'}
                  alt="Profile"
                  className="w-24 h-24 rounded-full object-cover"
                />
              </div>
              
              <div><strong>Username:</strong> {selectedWasher.userName}</div>
              <div><strong>Full Name:</strong> {selectedWasher.fullName}</div>
              <div><strong>Email:</strong> {selectedWasher.email}</div>
              <div><strong>Phone:</strong> {selectedWasher.phoneNumber}</div>
              <div><strong>Status:</strong> {selectedWasher.active ? 'Active' : 'Inactive'}</div>
              <div><strong>Created:</strong> {dayjs(selectedWasher.createdAt).format('MMM D, YYYY h:mm A')}</div>
              <div><strong>Updated:</strong> {dayjs(selectedWasher.updatedAt).format('MMM D, YYYY h:mm A')}</div>
              <div><strong>Number Of Orders Accepted:</strong> {selectedWasher.orderIds?.length || 0}</div>
              <div><strong>Rating:</strong> {selectedWasher.averageRating ?? 0}</div>
            </div>
            
            <button
              onClick={() => setSelectedWasher(null)}
              className="w-full mt-6 border border-gray-300 py-2 rounded-lg hover:bg-gray-50 transition-colors"
            >
              Close
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default WasherManagement;