import React, { useEffect, useState } from 'react';
import AdminAPI from '../api/adminApi';
import { useToast } from '../components/Toast';

const AddOnsManagement = () => {
  const [addOns, setAddOns] = useState([]);
  const [addOnData, setAddOnData] = useState({
    name: '',
    description: '',
    price: '',
  });
  const [editingId, setEditingId] = useState(null);
  const [isFormVisible, setIsFormVisible] = useState(false);
  const toast = useToast();

  const fetchAddOns = async () => {
    try {
      const res = await AdminAPI.get('/addons');
      setAddOns(res.data);
    } catch (err) {
      console.error('Error fetching add-ons:', err);
    }
  };

  const createOrUpdateAddOn = async () => {
    try {
      const payload = {
        ...addOnData,
        price: parseFloat(addOnData.price),
      };

      if (editingId) {
        await AdminAPI.put(`/addons/${editingId}`, payload);
      } else {
        await AdminAPI.post('/addons', payload);
      }

      fetchAddOns();
      setAddOnData({ name: '', description: '', price: '' });
      setEditingId(null);
      setIsFormVisible(false);
    } catch (err) {
      console.error('Error creating/updating add-on:', err);
    }
  };

  const handleEdit = (addon) => {
    setAddOnData({
      name: addon.name,
      description: addon.description,
      price: addon.price.toString(),
    });
    setEditingId(addon.id);
    setIsFormVisible(true);
  };

  const handleToggle = async (id) => {
    try {
      await AdminAPI.put(`/addons/${id}/toggle`);
      fetchAddOns();
    } catch (err) {
      console.error('Error toggling add-on:', err);
    }
  };

  useEffect(() => {
    fetchAddOns();
  }, []);

  return (
    <div className="p-6">
      <h2 className="text-2xl font-semibold mb-6">Add-Ons Management</h2>

      {!isFormVisible && (
        <button
          onClick={() => setIsFormVisible(true)}
          className="bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors mb-6"
        >
          + Create New Add-On
        </button>
      )}

      {isFormVisible && (
        <div className="bg-white rounded-lg shadow-sm border p-6 mb-6">
          <h3 className="text-lg font-semibold mb-4">
            {editingId ? 'Update Add-On' : 'Create New Add-On'}
          </h3>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Name</label>
              <input
                value={addOnData.name}
                onChange={(e) => setAddOnData({ ...addOnData, name: e.target.value })}
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
              <input
                value={addOnData.description}
                onChange={(e) => setAddOnData({ ...addOnData, description: e.target.value })}
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Price</label>
              <input
                type="number"
                value={addOnData.price}
                onChange={(e) => setAddOnData({ ...addOnData, price: e.target.value })}
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div className="flex space-x-3">
              <button
                onClick={createOrUpdateAddOn}
                className="bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors"
              >
                {editingId ? 'Update' : 'Add'} Add-On
              </button>
              <button
                onClick={() => {
                  setAddOnData({ name: '', description: '', price: '' });
                  setEditingId(null);
                  setIsFormVisible(false);
                }}
                className="bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}

      <h3 className="text-lg font-medium mb-4">All Add-Ons</h3>

      <div className="bg-white rounded-lg shadow-sm border overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Description</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Price</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {addOns.map((addon) => (
                <tr key={addon.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{addon.id}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{addon.name}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{addon.description}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                    {new Intl.NumberFormat('en-US', {
                      style: 'currency',
                      currency: 'USD',
                    }).format(addon.price)}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                      addon.active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                    }`}>
                      {addon.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center">
                    <div className="flex justify-center space-x-2">
                      <button
                        onClick={() => handleEdit(addon)}
                        className="text-blue-600 hover:text-blue-900 p-1 rounded"
                        title="Edit"
                      >
                        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                        </svg>
                      </button>
                      <button
                        onClick={() => handleToggle(addon.id)}
                        className={`relative inline-flex h-3 w-6 items-center rounded-full transition-colors m-1 ${
                          addon.active ? 'bg-green-500' : 'bg-gray-300'
                        }`}
                        title={addon.active ? 'Deactivate' : 'Activate'}
                      >
                        <span
                          className={`inline-block h-2 w-2 transform rounded-full bg-white transition-transform ${
                            addon.active ? 'translate-x-3' : 'translate-x-0.5'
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
    </div>
  );
};

export default AddOnsManagement;
