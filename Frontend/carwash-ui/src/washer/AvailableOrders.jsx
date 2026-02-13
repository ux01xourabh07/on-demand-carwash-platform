import React, { useEffect, useState } from 'react';
import WasherAPI from '../api/washerApi';
import dayjs from 'dayjs';
import { useToast } from '../components/Toast';

const AvailableOrders = ({ washerUsername }) => {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [carDetails, setCarDetails] = useState(null);
  const toast = useToast();

  const fetchOrders = async () => {
    try {
      const res = await WasherAPI.get('/orders/all/available');
      setOrders(res.data);
    } catch (err) {
      toast.error('Failed to fetch orders');
    }
  };

  const fetchCarDetails = async (customerUsername, carID) => {
    try {
      const res = await WasherAPI.get(`/get/car/customer/${customerUsername}/car/${carID}`);
      setCarDetails(res.data);
    } catch (err) {
      toast.error('Failed to fetch car details');
    }
  };

  const handleViewDetails = (order) => {
    setSelectedOrder(order);
    fetchCarDetails(order.customerUsername, order.carID);
  };

  const acceptOrder = async (orderID) => {
    try {
      await WasherAPI.put(`/orders/${orderID}/assign/${washerUsername}`);
      toast.success('Order accepted successfully');
      fetchOrders();
      setSelectedOrder(null);
      setCarDetails(null);
    } catch (err) {
      toast.error('Failed to accept order');
    }
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  return (
    <div className="space-y-6">
      <h2 className="text-2xl font-bold text-gray-900">Available Orders</h2>
      
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Order ID</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Customer</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Total Payment</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Scheduled Date</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Location</th>
                <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {orders.length > 0 ? (
                orders.map((order) => (
                  <tr key={order.orderID} className="hover:bg-gray-50">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{order.orderID}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.customerUsername}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">${order.totalPayment?.toFixed(2)}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{dayjs(order.scheduledDate).format('DD MMM YYYY, h:mm A')}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.location}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-center">
                      <button
                        onClick={() => handleViewDetails(order)}
                        className="text-blue-600 hover:text-blue-900 p-2 rounded-full hover:bg-blue-50"
                        title="View Details"
                      >
                        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                        </svg>
                      </button>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={6} className="px-6 py-8 text-center text-gray-500">
                    No orders available
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {selectedOrder && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-xl shadow-xl max-w-md w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6 space-y-4">
              <h3 className="text-xl font-semibold text-gray-900">Order Details</h3>
              
              <div className="space-y-3">
                <p><span className="font-medium">Order ID:</span> {selectedOrder.orderID}</p>
                <p><span className="font-medium">Plan:</span> {selectedOrder.washPlan?.planName} - ${selectedOrder.washPlan?.price?.toFixed(2)}</p>
                <p><span className="font-medium">Add-Ons:</span> {selectedOrder.addOns?.length ? selectedOrder.addOns.map((a) => a.name).join(', ') : 'None'}</p>
                <p><span className="font-medium">Customer:</span> {selectedOrder.customerUsername}</p>
                <p><span className="font-medium">Status:</span> {selectedOrder.status}</p>
                <p><span className="font-medium">Scheduled Date:</span> {dayjs(selectedOrder.scheduledDate).format('DD MMM YYYY, h:mm A')}</p>
                <p><span className="font-medium">Location:</span> {selectedOrder.location}</p>

                {carDetails ? (
                  <>
                    <p><span className="font-medium">Car:</span> {carDetails.brand}, {carDetails.model}</p>
                    <p><span className="font-medium">License Plate:</span> {carDetails.licensePlate}</p>
                    <p><span className="font-medium">Color:</span> {carDetails.color}</p>
                    {carDetails.image && (
                      <img src={carDetails.image} alt="Car" className="w-full rounded-lg" />
                    )}
                  </>
                ) : (
                  <p className="text-gray-500">Loading car details...</p>
                )}
              </div>

              <div className="flex space-x-3 pt-4">
                <button
                  onClick={() => acceptOrder(selectedOrder.orderID)}
                  className="flex-1 bg-blue-600 text-white py-2 px-4 rounded-lg hover:bg-blue-700 transition-colors"
                >
                  Accept Order
                </button>
                <button
                  onClick={() => { setSelectedOrder(null); setCarDetails(null); }}
                  className="flex-1 border border-gray-300 py-2 px-4 rounded-lg hover:bg-gray-50 transition-colors"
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

export default AvailableOrders;
