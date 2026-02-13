import React, { useEffect, useState } from 'react';
import WasherAPI from '../api/washerApi';
import dayjs from 'dayjs';
import { useToast } from '../components/Toast';

const AcceptedOrders = ({ washerUsername }) => {
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [carDetails, setCarDetails] = useState(null);
  const [groupVisibility, setGroupVisibility] = useState({
    IN_PROGRESS: true,
    READY: true,
    COMPLETED: true,
  });

  const toast = useToast();

  const fetchOrders = async () => {
    try {
      const res = await WasherAPI.get(`/orders/${washerUsername}`);
      setOrders(res.data);
    } catch (err) {
      toast.error('Error fetching orders');
    }
  };

  const fetchCarDetails = async (customerUsername, carID) => {
    try {
      const res = await WasherAPI.get(`/get/car/customer/${customerUsername}/car/${carID}`);
      setCarDetails(res.data);
    } catch (err) {
      toast.error('Error fetching car details');
    }
  };

  const handleViewDetails = (order) => {
    setSelectedOrder(order);
    fetchCarDetails(order.customerUsername, order.carID);
  };

  const markReady = async (orderID) => {
    try {
      await WasherAPI.put(`/orders/${orderID}/ready/${washerUsername}`);
      toast.success('Order marked as Ready');
      fetchOrders();
      setSelectedOrder(null);
      setCarDetails(null);
    } catch (err) {
      toast.error('Error marking order as Ready');
    }
  };

  const markComplete = async (orderID) => {
    try {
      await WasherAPI.put(`/orders/${orderID}/complete/${washerUsername}`);
      toast.success('Order marked as Complete');
      fetchOrders();
      setSelectedOrder(null);
      setCarDetails(null);
    } catch (err) {
      toast.error('Error marking order as Complete');
    }
  };

  const toggleGroup = (status) => {
    setGroupVisibility((prev) => ({
      ...prev,
      [status]: !prev[status],
    }));
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  const groupedOrders = {
    IN_PROGRESS: orders.filter(o => o.status === 'IN_PROGRESS'),
    READY: orders.filter(o => o.status === 'READY'),
    COMPLETED: orders.filter(o => o.status === 'COMPLETED'),
  };

  return (
    <div className="p-6">
      <h2 className="text-2xl font-semibold mb-6">Accepted Orders</h2>

      <div className="bg-white rounded-lg shadow-sm border p-6">
        {['IN_PROGRESS', 'READY', 'COMPLETED'].map((status) => (
          groupedOrders[status].length > 0 && (
            <div key={status} className="mb-8">
              <h3
                className="text-lg font-medium mb-4 cursor-pointer select-none flex items-center hover:text-blue-600"
                onClick={() => toggleGroup(status)}
              >
                {status.replace('_', ' ')} 
                <span className="ml-2">{groupVisibility[status] ? '▼' : '▶'}</span>
              </h3>

              {groupVisibility[status] && (
                <div className="overflow-x-auto">
                  <table className="w-full">
                    <thead className="bg-gray-50">
                      <tr>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Order ID</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Customer</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Scheduled Date</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Location</th>
                        <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="bg-white divide-y divide-gray-200">
                      {groupedOrders[status].map((order) => (
                        <tr key={order.orderID} className="hover:bg-gray-50">
                          <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{order.orderID}</td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{order.customerUsername}</td>
                          <td className="px-6 py-4 whitespace-nowrap">
                            <span className={`px-2 py-1 text-xs font-medium rounded-full ${
                              order.status === 'IN_PROGRESS' ? 'bg-yellow-100 text-yellow-800' :
                              order.status === 'READY' ? 'bg-blue-100 text-blue-800' :
                              'bg-green-100 text-green-800'
                            }`}>
                              {order.status}
                            </span>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{dayjs(order.scheduledDate).format('dddd, D MMM YYYY - h:mm A')}</td>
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
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )
        ))}
      </div>

      {selectedOrder && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg shadow-xl max-w-md w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6 space-y-4">
              <h3 className="text-lg font-semibold">Order Details</h3>
              
              <div className="space-y-3">
                <p><span className="font-medium">Order ID:</span> {selectedOrder.orderID}</p>
                <p><span className="font-medium">Plan:</span> {selectedOrder.washPlan?.planName} - ${selectedOrder.washPlan?.price?.toFixed(2)}</p>
                <p><span className="font-medium">Add-Ons:</span> {selectedOrder.addOns?.length ? selectedOrder.addOns.map((a) => a.name).join(', ') : 'None'}</p>
                <p><span className="font-medium">Status:</span> {selectedOrder.status}</p>
                <p><span className="font-medium">Scheduled Date:</span> {dayjs(selectedOrder.scheduledDate).format('dddd, D MMM YYYY - h:mm A')}</p>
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
                {selectedOrder.status === 'IN_PROGRESS' && (
                  <button
                    onClick={() => markReady(selectedOrder.orderID)}
                    className="flex-1 bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors"
                  >
                    Mark Ready
                  </button>
                )}
                {selectedOrder.status === 'READY' && (
                  <button
                    onClick={() => markComplete(selectedOrder.orderID)}
                    className="flex-1 bg-green-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-green-700 transition-colors"
                  >
                    Mark Complete
                  </button>
                )}
                <button
                  onClick={() => { setSelectedOrder(null); setCarDetails(null); }}
                  className="flex-1 bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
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

export default AcceptedOrders;
