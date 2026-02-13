import React, { useEffect, useState } from 'react';
import AdminAPI from '../api/adminApi';
import { useToast } from '../components/Toast';

const PlanManagement = () => {
  const [plans, setPlans] = useState([]);
  const [planData, setPlanData] = useState({
    planName: '',
    description: '',
    price: '',
    createdBy: '',
  });
  const [editingId, setEditingId] = useState(null);
  const [isFormVisible, setIsFormVisible] = useState(false);
  const [loading, setLoading] = useState(false);
  const toast = useToast();

  const username = localStorage.getItem('username') || '';

  const fetchPlans = async () => {
    try {
      const res = await AdminAPI.get('/plans');
      setPlans(res.data);
    } catch (err) {
      console.error('Error fetching plans:', err);
    }
  };

  const createOrUpdatePlan = async () => {
    if (!planData.planName || !planData.price || !username || !planData.description) {
      toast.warning('Please fill all required fields.');
      return;
    }

    try {
      setLoading(true);
      const payload = {
        ...planData,
        price: parseFloat(planData.price),
        createdBy: username,
      };

      if (editingId) {
        await AdminAPI.put(`/plans/${editingId}`, payload);
      } else {
        await AdminAPI.post('/create/plans', payload);
      }

      fetchPlans();
      resetForm();
    } catch (err) {
      console.error('Error creating/updating plan:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = async (id) => {
    try {
      const res = await AdminAPI.get(`/plans/${id}`);
      setPlanData({
        planName: res.data.planName,
        description: res.data.description,
        price: res.data.price.toString(),
        createdBy: res.data.createdBy,
      });
      setEditingId(id);
      setIsFormVisible(true);
    } catch (err) {
      console.error('Error fetching plan details:', err);
    }
  };

  const handleToggle = async (id) => {
    try {
      await AdminAPI.put(`/plans/${id}/toggle`);
      fetchPlans();
    } catch (err) {
      console.error('Error toggling plan status:', err);
    }
  };

  const resetForm = () => {
    setPlanData({
      planName: '',
      description: '',
      price: '',
      createdBy: '',
    });
    setEditingId(null);
    setIsFormVisible(false);
  };

  useEffect(() => {
    fetchPlans();
  }, []);

  return (
    <div className="p-6">
      <h2 className="text-2xl font-semibold mb-6">Plan Management</h2>

      {!isFormVisible && (
        <button
          onClick={() => setIsFormVisible(true)}
          className="bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors mb-6"
        >
          + Create New Plan
        </button>
      )}

      {isFormVisible && (
        <div className="bg-white rounded-lg shadow-sm border p-6 mb-6">
          <h3 className="text-lg font-semibold mb-4">
            {editingId ? 'Update Plan' : 'Create New Plan'}
          </h3>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Package Name</label>
              <input
                value={planData.planName}
                onChange={(e) => setPlanData({ ...planData, planName: e.target.value })}
                required
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
              <input
                value={planData.description}
                onChange={(e) => setPlanData({ ...planData, description: e.target.value })}
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Price</label>
              <input
                type="number"
                value={planData.price}
                onChange={(e) => setPlanData({ ...planData, price: e.target.value })}
                required
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Created By</label>
              <input
                value={username}
                readOnly
                className="w-full p-3 border border-gray-300 rounded-lg bg-gray-100"
              />
            </div>
            <div className="flex space-x-3">
              <button
                onClick={createOrUpdatePlan}
                disabled={loading}
                className="bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 disabled:bg-gray-300 transition-colors flex items-center"
              >
                {loading ? (
                  <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></div>
                ) : null}
                {editingId ? 'Update' : 'Create'} Plan
              </button>
              <button
                onClick={resetForm}
                className="bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}

      <h3 className="text-lg font-medium mb-4">All Plans</h3>

      <div className="bg-white rounded-lg shadow-sm border overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Package Name</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Description</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Price</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Created By</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {plans.map((plan) => (
                <tr key={plan.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{plan.id}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{plan.planName}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{plan.description}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                    {new Intl.NumberFormat('en-IN', {
                      style: 'currency',
                      currency: 'USD',
                    }).format(plan.price)}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{plan.createdBy}</td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                      plan.active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                    }`}>
                      {plan.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-center">
                    <div className="flex justify-center space-x-2">
                      <button
                        onClick={() => handleEdit(plan.id)}
                        className="text-blue-600 hover:text-blue-900 p-1 rounded"
                        title="Edit"
                      >
                        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                        </svg>
                      </button>
                      <button
                        onClick={() => handleToggle(plan.id)}
                        className={`relative inline-flex h-3 w-6 items-center rounded-full transition-colors m-1 ${
                          plan.active ? 'bg-green-500' : 'bg-gray-300'
                        }`}
                        title={plan.active ? 'Deactivate' : 'Activate'}
                      >
                        <span
                          className={`inline-block h-2 w-2 transform rounded-full bg-white transition-transform ${
                            plan.active ? 'translate-x-3' : 'translate-x-0.5'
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

export default PlanManagement;
