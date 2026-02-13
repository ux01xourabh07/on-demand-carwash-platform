import React, { useEffect, useState } from 'react';
import { EyeIcon } from '@heroicons/react/24/outline';
import AdminAPI from '../api/adminApi';
import dayjs from 'dayjs';

const OrderManagement = () => {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [statusUpdate, setStatusUpdate] = useState('');
  const [assignModalOpen, setAssignModalOpen] = useState(false);
  const [selectedOrderForAssign, setSelectedOrderForAssign] = useState(null);
  const [washers, setWashers] = useState([]);
  const [selectedWasher, setSelectedWasher] = useState('');

  const fetchOrders = async () => {
    try {
      const res = await AdminAPI.get('/orders');
      setOrders(res.data);
    } catch (err) {
      console.error('Error fetching orders:', err);
    }
  };

  const openAssignModal = async (order) => {
    try {
      const res = await AdminAPI.get('/washer');
      setWashers(res.data);
      setSelectedOrderForAssign(order);
      setAssignModalOpen(true);
    } catch (err) {
      console.error('Error fetching washers:', err);
    }
  };

  const handleAssignWasher = async () => {
    try {
      await AdminAPI.put(`/orders/${selectedOrderForAssign.orderID}/assign/${selectedWasher}`);
      fetchOrders();
      setAssignModalOpen(false);
      setSelectedWasher('');
    } catch (err) {
      console.error('Error assigning washer:', err);
    }
  };

  const handleStatusChange = async () => {
    try {
      await AdminAPI.put(`/orders/status/${selectedOrder.orderID}?status=${statusUpdate}`);
      fetchOrders();
      setSelectedOrder(null);
    } catch (err) {
      console.error('Error updating order status:', err);
    }
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  const getStatusBadge = (status) => {
    const colors = {
      PENDING: 'bg-yellow-100 text-yellow-800',
      IN_PROGRESS: 'bg-blue-100 text-blue-800',
      READY: 'bg-purple-100 text-purple-800',
      PAID: 'bg-green-100 text-green-800',
      COMPLETED: 'bg-green-100 text-green-800',
      FAILED: 'bg-red-100 text-red-800',
      CANCELLED: 'bg-gray-100 text-gray-800',
    };
    return colors[status] || 'bg-gray-100 text-gray-800';
  };

  return (
    <div className="space-y-6">
      <h2 className="text-2xl font-bold text-gray-900">Order Management</h2>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Order ID</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Customer</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Washer</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Total Payment</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Scheduled Date</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Location</th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {orders.map((order) => (
                <tr key={order.orderID} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.orderID}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.customerUsername}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.washerUsername || 'N/A'}</td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 text-xs font-medium rounded-full ${getStatusBadge(order.status)}`}>
                      {order.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">${order.totalPayment?.toFixed(2)}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{dayjs(order.scheduledDate).format('MMM D, YYYY h:mm A')}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.location}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-center">
                    <div className="flex items-center justify-center space-x-2">
                      <button
                        onClick={() => {
                          setSelectedOrder(order);
                          setStatusUpdate(order.status);
                        }}
                        className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                        title="View Details"
                      >
                        <EyeIcon className="w-4 h-4" />
                      </button>
                      
                      <button
                        onClick={() => openAssignModal(order)}
                        disabled={order.status !== 'PAID'}
                        className="px-3 py-1 text-xs bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors"
                      >
                        Assign Washer
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Order Details Modal */}
      {selectedOrder && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 w-full max-w-lg max-h-[90vh] overflow-y-auto">
            <h3 className="text-xl font-semibold mb-4">Order Details</h3>
            
            <div className="space-y-3 mb-6">
              <div><strong>Order ID:</strong> {selectedOrder.orderID}</div>
              <div><strong>Customer:</strong> {selectedOrder.customerUsername}</div>
              <div><strong>Washer:</strong> {selectedOrder.washerUsername || 'N/A'}</div>
              <div><strong>Car ID:</strong> {selectedOrder.carID}</div>
              <div>
                <strong>Plan:</strong> {selectedOrder.washPlan?.planName} - $
                {selectedOrder.washPlan?.price?.toFixed(2)}
              </div>
              <div>
                <strong>Add-Ons:</strong>{' '}
                {selectedOrder.addOns?.length
                  ? selectedOrder.addOns.map((a) => a.name).join(', ')
                  : 'None'}
              </div>
              <div><strong>Total Payment:</strong> ${selectedOrder.totalPayment?.toFixed(2)}</div>
              <div><strong>Status:</strong> {selectedOrder.status}</div>
              <div><strong>Scheduled Date:</strong> {selectedOrder.scheduledDate}</div>
              <div><strong>Created At:</strong> {selectedOrder.createdAt}</div>
              <div><strong>Updated At:</strong> {selectedOrder.updatedAt}</div>
            </div>

            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">Status</label>
              <select
                value={statusUpdate}
                onChange={(e) => setStatusUpdate(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              >
                {[
                  'PENDING',
                  'IN_PROGRESS',
                  'READY',
                  'PAID',
                  'COMPLETED',
                  'FAILED',
                  'CANCELLED',
                ].map((status) => (
                  <option key={status} value={status}>
                    {status}
                  </option>
                ))}
              </select>
            </div>

            <div className="flex space-x-3">
              <button
                onClick={handleStatusChange}
                className="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition-colors"
              >
                Update Status
              </button>
              <button
                onClick={() => setSelectedOrder(null)}
                className="flex-1 border border-gray-300 py-2 rounded-lg hover:bg-gray-50 transition-colors"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Assign Washer Modal */}
      {assignModalOpen && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 w-full max-w-md">
            <h3 className="text-xl font-semibold mb-4">Assign Washer</h3>
            
            <div className="mb-4">
              <strong>Order ID:</strong> {selectedOrderForAssign?.orderID}
            </div>
            
            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">Select Washer</label>
              <select
                value={selectedWasher}
                onChange={(e) => setSelectedWasher(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">Choose a washer...</option>
                {washers.map((washer) => (
                  <option key={washer.userName} value={washer.userName}>
                    {washer.fullName} ({washer.userName})
                  </option>
                ))}
              </select>
            </div>
            
            <div className="flex space-x-3">
              <button
                onClick={handleAssignWasher}
                disabled={!selectedWasher}
                className="flex-1 bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors"
              >
                Assign
              </button>
              <button
                onClick={() => setAssignModalOpen(false)}
                className="flex-1 border border-gray-300 py-2 rounded-lg hover:bg-gray-50 transition-colors"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default OrderManagement;