import React, { useEffect, useState } from "react";
import WasherAPI from "../api/washerApi";
import API from "../api/axios";
import { useToast } from "../components/Toast";

const WasherProfile = ({ washerUsername }) => {
  const [profile, setProfile] = useState({});
  const [editMode, setEditMode] = useState(false);
  const [passwords, setPasswords] = useState({
    current: "",
    new: "",
    confirm: "",
  });
  const toast = useToast();

  useEffect(() => {
    WasherAPI.get(`/username/${washerUsername}`)
      .then((res) => setProfile(res.data))
      .catch(() => toast.error("Failed to load profile"));
  }, [washerUsername]);

  const handleChange = (e) => {
    setProfile({ ...profile, [e.target.name]: e.target.value });
  };

  const handlePasswordChange = (e) => {
    setPasswords({ ...passwords, [e.target.name]: e.target.value });
  };

  const verifyCurrentPassword = async () => {
    try {
      await API.post("/auth/api/v1/auth/verify-password", {
        username: washerUsername,
        currentPassword: passwords.current,
        newPassword: passwords.new,
      });
      return true;
    } catch (error) {
      toast.error("Current password is incorrect");
      return false;
    }
  };

  const handleImageUpload = (e) => {
    const file = e.target.files[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onloadend = () => {
      setProfile({ ...profile, profileImageUrl: reader.result });
    };
    reader.readAsDataURL(file);
  };

  const validate = () => {
    const emailRegex = /^[\w.-]+@([\w-]+\.)+[\w-]{2,4}$/;
    if (!emailRegex.test(profile.email)) {
      toast.warning("Invalid email format");
      return false;
    }
    if (!/^\d{10}$/.test(profile.phoneNumber)) {
      toast.warning("Phone number must be 10 digits");
      return false;
    }
    return true;
  };

  const updateProfile = async () => {
    if (!validate()) return;

    const updatedData = { ...profile };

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

    WasherAPI.put(`/update/username/${washerUsername}`, updatedData)
      .then(() => {
        toast.success("Profile updated successfully");
        setEditMode(false);
        setPasswords({ current: "", new: "", confirm: "" });
      })
      .catch(() => toast.error("Failed to update profile"));
  };

  return (
    <div className="p-6">
      <h2 className="text-2xl font-semibold mb-6">Washer Profile</h2>

      <div className="bg-white rounded-lg shadow-sm border p-6">
        <div className="flex flex-col items-center space-y-6">
          {profile.profileImageUrl && (
            <img
              alt="Profile"
              src={profile.profileImageUrl}
              className="w-24 h-24 rounded-full object-cover"
            />
          )}

          {!editMode ? (
            <div className="text-center space-y-4 w-full max-w-md">
              <div className="space-y-3">
                <p>
                  <span className="font-medium">Full Name:</span>{" "}
                  {profile.fullName}
                </p>
                <p>
                  <span className="font-medium">Email:</span> {profile.email}
                </p>
                <p>
                  <span className="font-medium">Phone:</span>{" "}
                  {profile.phoneNumber}
                </p>
                <p>
                  <span className="font-medium">Rating:</span>{" "}
                  {profile.averageRating}
                </p>
                <p>
                  <span className="font-medium">Orders Accepted:</span>{" "}
                  {profile.orderIds?.length || 0}
                </p>
              </div>
              <button
                onClick={() => setEditMode(true)}
                className="bg-blue-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-blue-700 transition-colors"
              >
                Edit Profile
              </button>
            </div>
          ) : (
            <div className="w-full max-w-md space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Full Name
                </label>
                <input
                  name="fullName"
                  value={profile.fullName || ""}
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
                  value={profile.email || ""}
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
                  value={profile.phoneNumber || ""}
                  onChange={handleChange}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>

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

              <div>
                <label className="block w-full bg-gray-100 text-gray-700 py-2 px-4 rounded-lg cursor-pointer hover:bg-gray-200 transition-colors text-center">
                  Upload Profile Image
                  <input
                    type="file"
                    accept="image/*"
                    className="hidden"
                    onChange={handleImageUpload}
                  />
                </label>
              </div>

              <div className="flex space-x-3 pt-4">
                <button
                  onClick={updateProfile}
                  className="flex-1 bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors"
                >
                  Save Changes
                </button>
                <button
                  onClick={() => setEditMode(false)}
                  className="flex-1 bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
                >
                  Cancel
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default WasherProfile;
