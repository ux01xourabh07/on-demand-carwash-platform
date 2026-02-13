import React, { useEffect, useState } from 'react';
import AdminAPI from '../api/adminApi';
import dayjs from 'dayjs';
import API from '../api/axios';
import { useToast } from '../components/Toast';

const CustomerManagement = () => {
  const [customers, setCustomers] = useState([]);
  const [editingUsername, setEditingUsername] = useState(null);
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [customerData, setCustomerData] = useState({
    userName: '',
    fullName: '',
    password: '',
    email: '',
    phoneNumber: '',
    profileImageUrl: '',
  });
  const [isChangingPassword, setIsChangingPassword] = useState(false);
  const [newPassword, setNewPassword] = useState('');
  const toast = useToast();

  const fetchCustomers = async () => {
    try {
      const res = await AdminAPI.get('/customers');
      setCustomers(res.data);
    } catch (err) {
      console.error('Failed to fetch customers:', err);
    }
  };

  useEffect(() => {
    fetchCustomers();
  }, []);

  const handleFileChange = async (e) => {
    e.preventDefault();
    e.stopPropagation();
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onloadend = () => {
      setCustomerData((prev) => ({
        ...prev,
        profileImageUrl: reader.result,
      }));
    };
    reader.readAsDataURL(file);
  };

  
const handleChangePassword = async () => {
  if (newPassword.length < 8) return toast.warning('Password must be at least 8 characters.');
  try {
    await API.put(`/auth/api/v1/admin/change/password/username/${customerData.userName}/password/${newPassword}`);
    toast.success('Password changed successfully.');
    setIsChangingPassword(false);
    setNewPassword('');
  } catch (err) {
    console.error('Error changing password:', err);
    toast.error('Failed to change password.');
  }
};


  const handleChange = (e) => {
    const { name, value } = e.target;
    setCustomerData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const createOrUpdateCustomer = async () => {
    try {
      await AdminAPI.put(`/customers/${editingUsername}/update`, customerData);
      fetchCustomers();
      resetForm();
    } catch (err) {
      console.error('Error saving customer:', err);
    }
  };

  const handleEdit = async (username) => {
    try {
      const res = await AdminAPI.get(`/customers/${username}`);
      setCustomerData({
        userName: res.data.userName,
        fullName: res.data.fullName,
        password: res.data.password || '',
        email: res.data.email,
        phoneNumber: res.data.phoneNumber,
        profileImageUrl: res.data.profileImageUrl || '',
      });
      setEditingUsername(username);
    } catch (err) {
      console.error('Error fetching customer details:', err);
    }
  };

  const handleActivate = async (username) => {
    await AdminAPI.put(`/customers/activate/${username}`);
    fetchCustomers();
  };

  const handleDeactivate = async (username) => {
    await AdminAPI.put(`/customers/deactivate/${username}`);
    fetchCustomers();
  };

  const resetForm = () => {
    setCustomerData({
      userName: '',
      fullName: '',
      password: '',
      email: '',
      phoneNumber: '',
      profileImageUrl: '',
    });
    setEditingUsername(null);
  };

  return (
    <div className="p-6">
      <h2 className="text-2xl font-semibold mb-6">Customer Management</h2>

      {/* Edit Modal */}
      {editingUsername && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg shadow-xl max-w-md w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6">
              <h3 className="text-lg font-semibold mb-4">Update Customer</h3>
              <form onSubmit={(e) => { e.preventDefault(); createOrUpdateCustomer(); }} className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
                  <input
                    name="userName"
                    value={customerData.userName}
                    onChange={handleChange}
                    disabled
                    className="w-full p-3 border border-gray-300 rounded-lg bg-gray-100"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                  <input
                    name="fullName"
                    value={customerData.fullName}
                    onChange={handleChange}
                    required
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                  <input
                    name="email"
                    type="email"
                    value={customerData.email}
                    onChange={handleChange}
                    required
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Phone Number</label>
                  <input
                    name="phoneNumber"
                    value={customerData.phoneNumber}
                    onChange={handleChange}
                    required
                    className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                  />
                </div>
                
                {customerData.userName && (
                  <button
                    type="button"
                    onClick={() => setIsChangingPassword(!isChangingPassword)}
                    className="w-full bg-gray-100 text-gray-700 py-2 px-4 rounded-lg hover:bg-gray-200 transition-colors"
                  >
                    Change Password
                  </button>
                )}
                
                {isChangingPassword && (
                  <div className="space-y-3">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">New Password</label>
                      <input
                        type="password"
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                        className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                      />
                    </div>
                    <button
                      type="button"
                      onClick={handleChangePassword}
                      className="w-full bg-blue-600 text-white py-2 px-4 rounded-lg hover:bg-blue-700 transition-colors"
                    >
                      Submit New Password
                    </button>
                  </div>
                )}

                <div>
                  <label className="block w-full bg-gray-100 text-gray-700 py-2 px-4 rounded-lg cursor-pointer hover:bg-gray-200 transition-colors text-center">
                    Upload Profile Image
                    <input 
                      type="file" 
                      accept="image/*" 
                      className="hidden" 
                      onChange={handleFileChange}
                      onClick={(e) => e.stopPropagation()}
                    />
                  </label>
                </div>
                
                {customerData.profileImageUrl && (
                  <div className="flex justify-center">
                    <img src={customerData.profileImageUrl} alt="Profile" className="w-24 h-24 rounded-lg object-cover" />
                  </div>
                )}
                
                <div className="flex space-x-3 pt-4">
                  <button
                    type="submit"
                    className="flex-1 bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors"
                  >
                    Update
                  </button>
                  <button
                    type="button"
                    onClick={resetForm}
                    className="flex-1 bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      <h3 className="text-lg font-medium mb-4">All Customers</h3>
      <div className="bg-white rounded-lg shadow-sm border overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Username</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Email</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Orders</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Phone</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {customers.map((c) => (
                <tr key={c.userName} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{c.userName}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{c.email}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{c.orderIDs.length}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{c.phoneNumber}</td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                      c.active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                    }`}>
                      {c.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center">
                    <div className="flex justify-center space-x-2">
                      <button
                        onClick={() => handleEdit(c.userName)}
                        className="text-blue-600 hover:text-blue-900 p-1 rounded"
                        title="Edit"
                      >
                        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                        </svg>
                      </button>
                      <button
                        onClick={() => setSelectedCustomer(c)}
                        className="text-green-600 hover:text-green-900 p-1 rounded"
                        title="View Profile"
                      >
                        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                        </svg>
                      </button>
                      <button
                        onClick={() => c.active ? handleDeactivate(c.userName) : handleActivate(c.userName)}
                        className={`relative inline-flex h-3 w-6 items-center rounded-full transition-colors m-1 ${
                          c.active ? 'bg-green-500' : 'bg-gray-300'
                        }`}
                        title={c.active ? 'Deactivate' : 'Activate'}
                      >
                        <span
                          className={`inline-block h-2 w-2 transform rounded-full bg-white transition-transform ${
                            c.active ? 'translate-x-3' : 'translate-x-0.5'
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

      {/* View Modal */}
      {selectedCustomer && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg shadow-xl max-w-md w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6">
              <h3 className="text-lg font-semibold mb-4">Customer Profile</h3>
              <div className="space-y-4 text-center">
                <img src={selectedCustomer.profileImageUrl} alt="Profile" className="w-24 h-24 rounded-full object-cover mx-auto" />
                <div className="space-y-2 text-left">
                  <p><span className="font-medium">Username:</span> {selectedCustomer.userName}</p>
                  <p><span className="font-medium">Full Name:</span> {selectedCustomer.fullName}</p>
                  <p><span className="font-medium">Email:</span> {selectedCustomer.email}</p>
                  <p><span className="font-medium">Phone:</span> {selectedCustomer.phoneNumber}</p>
                  <p><span className="font-medium">Status:</span> {selectedCustomer.active ? 'Active' : 'Inactive'}</p>
                  <p><span className="font-medium">Orders Placed:</span> {selectedCustomer.orderIDs?.length || 0}</p>
                  <p><span className="font-medium">Cars:</span> {selectedCustomer.carIDs?.length || 0}</p>
                  <p><span className="font-medium">Created:</span> {dayjs(selectedCustomer.createdAt).format('dddd, D MMM YYYY - h:mm A')}</p>
                  <p><span className="font-medium">Updated:</span> {dayjs(selectedCustomer.updatedAt).format('dddd, D MMM YYYY - h:mm A')}</p>
                </div>
                <button
                  onClick={() => setSelectedCustomer(null)}
                  className="w-full bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CustomerManagement;
