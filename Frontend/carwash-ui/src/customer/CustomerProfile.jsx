import React, { useEffect, useState } from "react";
import CustomerAPI from "../api/customerApi";
import { useToast } from "../components/Toast";
import API from "../api/axios";
const CustomerProfile = () => {
  const username = localStorage.getItem("username");
  const [customer, setCustomer] = useState(null);
  const [editMode, setEditMode] = useState(false);
  const [formData, setFormData] = useState({});
  const [passwords, setPasswords] = useState({
    current: "",
    new: "",
    confirm: "",
  });
  const toast = useToast();

  useEffect(() => {
    const fetchCustomer = async () => {
      try {
        const res = await CustomerAPI.get(`/${username}`);
        setCustomer(res.data);
        setFormData(res.data);
      } catch (error) {
        toast.error("Failed to load profile");
      }
    };
    fetchCustomer();
  }, [username]);

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handlePasswordChange = (e) => {
    setPasswords({ ...passwords, [e.target.name]: e.target.value });
  };

  const handleImageUpload = (e) => {
    e.preventDefault();
    e.stopPropagation();
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onloadend = () => {
      setFormData({ ...formData, profileImageUrl: reader.result });
    };
    reader.readAsDataURL(file);
  };

  const verifyCurrentPassword = async () => {
    try {
      await API.post("/auth/api/v1/auth/verify-password", {
        username,
        currentPassword: passwords.current,
        newPassword: passwords.new,
      });
      return true;
    } catch (error) {
      toast.error("Current password is incorrect");
      return false;
    }
  };

  const handleSave = async () => {
    const updatedData = { ...formData };

    if (passwords.new || passwords.confirm || passwords.current) {
      if (passwords.new !== passwords.confirm) {
        toast.warning("New passwords do not match");
        return;
      }
      if (passwords.new.trim() !== "") {
        const isVerified = await verifyCurrentPassword();
        if (!isVerified) return;
        updatedData.password = passwords.new;
      }
    }

    try {
      await CustomerAPI.put(`/update/${username}`, updatedData);
      setCustomer(updatedData);
      setEditMode(false);
      setPasswords({ current: "", new: "", confirm: "" });
      toast.success("Profile updated successfully");
    } catch (error) {
      toast.error("Failed to update profile");
    }
  };

  if (!customer) return <div className="p-6">Loading...</div>;

  return (
    <div className="p-6">
      <div className="bg-white rounded-lg shadow-sm border p-6 max-w-4xl mx-auto">
        <div className="flex items-center mb-6">
          <img
            src={formData.profileImageUrl}
            alt="Profile"
            className="w-24 h-24 rounded-full object-cover mr-6"
          />
          <div>
            <h2 className="text-2xl font-semibold">{customer.fullName}</h2>
            <p className="text-gray-600">@{customer.userName}</p>
            {editMode && (
              <label className="mt-2 inline-block bg-gray-100 text-gray-700 py-1 px-3 rounded cursor-pointer hover:bg-gray-200 transition-colors text-sm">
                Upload Image
                <input
                  type="file"
                  className="hidden"
                  accept="image/*"
                  onChange={handleImageUpload}
                  onClick={(e) => e.stopPropagation()}
                />
              </label>
            )}
          </div>
        </div>

        {!editMode ? (
          <div>
            <p className="mb-2">
              <span className="font-medium">Email:</span> {customer.email}
            </p>
            <p className="mb-4">
              <span className="font-medium">Phone:</span> {customer.phoneNumber}
            </p>
            <button
              onClick={() => setEditMode(true)}
              className="bg-blue-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-blue-700 transition-colors"
            >
              Edit Profile
            </button>
          </div>
        ) : (
          <div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Full Name
                </label>
                <input
                  name="fullName"
                  value={formData.fullName}
                  onChange={handleChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Email
                </label>
                <input
                  name="email"
                  type="email"
                  value={formData.email}
                  onChange={handleChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Phone Number
                </label>
                <input
                  name="phoneNumber"
                  value={formData.phoneNumber}
                  onChange={handleChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
            </div>

            <hr className="my-6" />

            <h3 className="text-lg font-medium mb-4">Change Password</h3>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Current Password
                </label>
                <input
                  name="current"
                  type="password"
                  value={passwords.current}
                  onChange={handlePasswordChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  New Password
                </label>
                <input
                  name="new"
                  type="password"
                  value={passwords.new}
                  onChange={handlePasswordChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Confirm Password
                </label>
                <input
                  name="confirm"
                  type="password"
                  value={passwords.confirm}
                  onChange={handlePasswordChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
            </div>

            <div className="flex space-x-3">
              <button
                onClick={handleSave}
                className="bg-blue-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-blue-700 transition-colors"
              >
                Save Changes
              </button>
              <button
                onClick={() => setEditMode(false)}
                className="bg-gray-200 text-gray-800 py-2 px-6 rounded-lg font-medium hover:bg-gray-300 transition-colors"
              >
                Cancel
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default CustomerProfile;
