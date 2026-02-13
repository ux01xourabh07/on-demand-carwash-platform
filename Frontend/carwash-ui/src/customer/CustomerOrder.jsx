import React, { useEffect, useRef, useState } from 'react';
import { useToast } from '../components/Toast';
import CustomerAPI from '../api/customerApi';
import API from '../api/axios';
import braintree from 'braintree-web';
import hostedFields from 'braintree-web/hosted-fields';

const CustomerOrder = () => {
  const [cars, setCars] = useState([]);
  const [plans, setPlans] = useState([]);
  const [addOns, setAddOns] = useState([]);
  const [selectedCar, setSelectedCar] = useState('');
  const [selectedPlan, setSelectedPlan] = useState('');
  const [selectedAddOns, setSelectedAddOns] = useState([]);
  const [scheduledDate, setScheduledDate] = useState('');
  const [clientToken, setClientToken] = useState(null);
  const [latestOrderId, setLatestOrderId] = useState(null);
  const [receiptText, setReceiptText] = useState('');
  const [showReceipt, setShowReceipt] = useState(false);
  const [loading, setLoading] = useState(false);
  const [paymentLoading, setPaymentLoading] = useState(false);
  const [showPayment, setShowPayment] = useState(false);
  const hostedFieldsInstance = useRef(null);
  const toast = useToast();
  const [location, setLocation] = useState('');
  const [step, setStep] = useState(1);

  const customerUsername = localStorage.getItem('username');

  useEffect(() => {
    fetchCars(); fetchPlans(); fetchAddOns(); fetchClientToken();
  }, []);

  const fetchCars = async () => {
    try {
      const res = await CustomerAPI.get(`/customer/${customerUsername}/cars`);
      setCars(res.data || []);
    } catch (err) { console.error(err); }
  };

  const fetchPlans = async () => {
    try {
      const res = await CustomerAPI.get(`/plans`);
      setPlans(res.data || []);
    } catch (err) { console.error(err); }
  };

  const fetchAddOns = async () => {
    try {
      const res = await CustomerAPI.get(`/all/addons`);
      setAddOns(res.data || []);
    } catch (err) { console.error(err); }
  };

  const fetchClientToken = async () => {
    try {
      const res = await API.get('/payment/api/v1/pay/client-token');
      setClientToken(res.data);
    } catch (err) { console.error(err); }
  };

  const handleAddOnChange = (id) => {
    setSelectedAddOns(prev => prev.includes(id)
      ? prev.filter(a => a !== id)
      : [...prev, id]);
  };
  const handleDownloadReceipt = async (orderId) => {
    try {
      const response = await API.get(`payment/api/v1/pay/receipt/${orderId}`, {
        responseType: 'blob',
      });
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `receipt_${orderId}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (error) {
      console.error('Error downloading receipt:', error);
    }
  };


  const handleCreateOrder = async () => {
    setLoading(true);
    try {
      const res = await CustomerAPI.post(`/${customerUsername}/orders/create`, {
        customerUsername,
        carID: selectedCar,
        packageID: selectedPlan,
        addOnIDs: selectedAddOns,
        scheduledDate,
        location,
      });
      setLatestOrderId(res.data.orderID);
      setStep(2);
      setShowPayment(true);
      toast.success('Order created successfully');
    } catch (err) {
      console.error(err);
      toast.error('Order creation failed');
    } finally {
      setLoading(false);
    }
  };


  useEffect(() => {
    if (!clientToken || !showPayment) return;

    console.log('Initializing Braintree with token:', clientToken);

    braintree.client.create({ authorization: clientToken }, (err, clientInstance) => {
      if (err) {
        console.error('Braintree client error:', err);
        toast.error('Payment system initialization failed');
        return;
      }

      console.log('Braintree client created successfully');

      setTimeout(() => {
        hostedFields.create({
          client: clientInstance,
          styles: {
            input: {
              'font-size': '16px',
              'font-family': 'system-ui, -apple-system, sans-serif',
              'color': '#424770',
              'padding': '12px 16px',
              'border': 'none',
              'background': 'transparent'
            },
            ':focus': {
              'color': '#424770',
              'outline': 'none'
            },
            '.invalid': {
              'color': '#e25950'
            }
          },
          fields: {
            number: { selector: '#card-number', placeholder: '1234 1234 1234 1234' },
            cvv: { selector: '#cvv', placeholder: 'CVC' },
            expirationDate: { selector: '#expiration-date', placeholder: 'MM / YY' },
          },
        }, (err, hf) => {
          if (err) {
            console.error("Hosted Fields error:", err);
            toast.error('Payment form initialization failed');
            return;
          }
          console.log('Hosted Fields created successfully');
          hostedFieldsInstance.current = hf;
        });
      }, 500);
    });
  }, [clientToken, showPayment]);

  const handlePaymentSubmit = () => {
    if (!hostedFieldsInstance.current) {
      toast.error('Payment form not ready');
      return;
    }
    setPaymentLoading(true);
    
    hostedFieldsInstance.current.tokenize((err, payload) => {
      if (err) {
        console.error('Tokenization error:', err);
        setPaymentLoading(false);
        return toast.error('Card validation failed: ' + err.message);
      }
      
      console.log('Payment nonce generated:', payload.nonce);
      
      API.post('/payment/api/v1/pay/process', null, {
        params: { nonce: payload.nonce, orderId: latestOrderId },
      })
        .then(res => {
          console.log('Payment response:', res.data);
          setReceiptText(res.data);
          setShowReceipt(true);
          setStep(3);
          toast.success('Payment successful');
        })
        .catch(err => {
          console.error('Payment error:', err.response?.data || err.message);
          toast.error('Payment failed: ' + (err.response?.data || err.message));
        })
        .finally(() => setPaymentLoading(false));
    });
  };

  const calculateTotal = () => {
    const planPrice = plans.find(p => p.id == selectedPlan)?.price || 0;
    const addOnPrice = selectedAddOns.reduce((sum, id) => {
      const addon = addOns.find(a => a.id == id);
      return sum + (addon?.price || 0);
    }, 0);
    return planPrice + addOnPrice;
  };

  return (
    <div className="max-w-4xl mx-auto p-6">
      {/* Progress Steps */}
      <div className="flex items-center justify-center mb-8">
        <div className="flex items-center space-x-4">
          <div className={`flex items-center justify-center w-8 h-8 rounded-full ${step >= 1 ? 'bg-blue-600 text-white' : 'bg-gray-200'}`}>
            1
          </div>
          <div className={`h-1 w-16 ${step >= 2 ? 'bg-blue-600' : 'bg-gray-200'}`}></div>
          <div className={`flex items-center justify-center w-8 h-8 rounded-full ${step >= 2 ? 'bg-blue-600 text-white' : 'bg-gray-200'}`}>
            2
          </div>
          <div className={`h-1 w-16 ${step >= 3 ? 'bg-blue-600' : 'bg-gray-200'}`}></div>
          <div className={`flex items-center justify-center w-8 h-8 rounded-full ${step >= 3 ? 'bg-blue-600 text-white' : 'bg-gray-200'}`}>
            3
          </div>
        </div>
      </div>

      {step === 1 && (
        <div className="bg-white rounded-lg shadow-sm border p-6">
          <h2 className="text-2xl font-semibold mb-6">Order Details</h2>
          
          <div className="space-y-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Select Car</label>
              <select 
                value={selectedCar} 
                onChange={e => setSelectedCar(e.target.value)}
                className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">Choose your car</option>
                {cars.map((car) => (
                  <option key={car.carID} value={car.carID}>
                    {car.brand} {car.model} - {car.licensePlate}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Select Plan</label>
              <div className="grid gap-3">
                {plans.map((plan) => (
                  <div 
                    key={plan.id}
                    onClick={() => setSelectedPlan(plan.id)}
                    className={`p-4 border rounded-lg cursor-pointer transition-all ${
                      selectedPlan == plan.id 
                        ? 'border-blue-500 bg-blue-50 ring-2 ring-blue-200' 
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                  >
                    <div className="flex justify-between items-start">
                      <div>
                        <h3 className="font-semibold text-gray-900">{plan.planName}</h3>
                        <p className="text-sm text-gray-600 mt-1">{plan.description}</p>
                      </div>
                      <span className="text-lg font-bold text-blue-600">${plan.price}</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Add-ons (Optional)</label>
              <div className="grid gap-2">
                {addOns.map((addon) => (
                  <div 
                    key={addon.id}
                    onClick={() => handleAddOnChange(addon.id)}
                    className={`p-3 border rounded-lg cursor-pointer transition-all ${
                      selectedAddOns.includes(addon.id)
                        ? 'border-blue-500 bg-blue-50'
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                  >
                    <div className="flex justify-between items-center">
                      <div>
                        <span className="font-medium">{addon.name}</span>
                        <p className="text-sm text-gray-600">{addon.description}</p>
                      </div>
                      <span className="font-semibold text-green-600">+${addon.price}</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Scheduled Date & Time</label>
                <input
                  type="datetime-local"
                  value={scheduledDate}
                  onChange={(e) => setScheduledDate(e.target.value)}
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Location</label>
                <input
                  type="text"
                  value={location}
                  onChange={(e) => setLocation(e.target.value)}
                  placeholder="Enter your address"
                  className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
            </div>

            <div className="bg-gray-50 p-4 rounded-lg">
              <div className="flex justify-between items-center text-lg font-semibold">
                <span>Total Amount:</span>
                <span className="text-blue-600">${calculateTotal().toFixed(2)}</span>
              </div>
            </div>

            <button
              onClick={handleCreateOrder}
              disabled={loading || !selectedCar || !selectedPlan || !scheduledDate || !location}
              className="w-full bg-blue-600 text-white py-3 px-4 rounded-lg font-medium hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors"
            >
              {loading ? 'Creating Order...' : 'Continue to Payment'}
            </button>
          </div>
        </div>
      )}

      {step === 2 && showPayment && (
        <div className="bg-white rounded-lg shadow-sm border p-6">
          <h2 className="text-2xl font-semibold mb-6">Payment Information</h2>
          
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            <div>
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Card Number</label>
                  <div id="card-number" className="w-full h-12 border border-gray-300 rounded-lg focus-within:ring-2 focus-within:ring-blue-500 focus-within:border-blue-500 bg-white"></div>
                </div>
                
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">Expiry Date</label>
                    <div id="expiration-date" className="w-full h-12 border border-gray-300 rounded-lg focus-within:ring-2 focus-within:ring-blue-500 focus-within:border-blue-500 bg-white"></div>
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">CVC</label>
                    <div id="cvv" className="w-full h-12 border border-gray-300 rounded-lg focus-within:ring-2 focus-within:ring-blue-500 focus-within:border-blue-500 bg-white"></div>
                  </div>
                </div>
              </div>

              <div className="mt-4 text-sm text-gray-600">
                <p>Test card: 4111 1111 1111 1111</p>
                <p>Expiry: Any future date, CVC: Any 3 digits</p>
              </div>

              <button
                onClick={handlePaymentSubmit}
                disabled={paymentLoading || !hostedFieldsInstance.current}
                className="w-full mt-6 bg-green-600 text-white py-3 px-4 rounded-lg font-medium hover:bg-green-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors flex items-center justify-center"
              >
                {paymentLoading ? (
                  <>
                    <svg className="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                    </svg>
                    Processing...
                  </>
                ) : (
                  `Pay $${calculateTotal().toFixed(2)}`
                )}
              </button>
            </div>

            <div className="bg-gray-50 p-6 rounded-lg">
              <h3 className="text-lg font-semibold mb-4">Order Summary</h3>
              <div className="space-y-3">
                {selectedPlan && (
                  <div className="flex justify-between">
                    <span>{plans.find(p => p.id == selectedPlan)?.planName}</span>
                    <span>${plans.find(p => p.id == selectedPlan)?.price}</span>
                  </div>
                )}
                {selectedAddOns.map(id => {
                  const addon = addOns.find(a => a.id == id);
                  return addon ? (
                    <div key={id} className="flex justify-between text-sm">
                      <span>{addon.name}</span>
                      <span>+${addon.price}</span>
                    </div>
                  ) : null;
                })}
                <div className="border-t pt-3 flex justify-between font-semibold text-lg">
                  <span>Total</span>
                  <span>${calculateTotal().toFixed(2)}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {step === 3 && showReceipt && (
        <div className="bg-white rounded-lg shadow-sm border p-6 text-center">
          <div className="mb-6">
            <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg className="w-8 h-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5 13l4 4L19 7"></path>
              </svg>
            </div>
            <h2 className="text-2xl font-semibold text-gray-900 mb-2">Payment Successful!</h2>
            <p className="text-gray-600">Thank you for your order. Your car wash has been scheduled.</p>
          </div>

          <div className="bg-gray-50 p-4 rounded-lg mb-6 text-left">
            <pre className="text-sm whitespace-pre-wrap">{receiptText}</pre>
          </div>

          <div className="flex flex-col sm:flex-row gap-4 justify-center">
            <button
              onClick={() => handleDownloadReceipt(latestOrderId)}
              className="bg-blue-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-blue-700 transition-colors"
            >
              Download Receipt
            </button>
            <button
              onClick={() => window.location.href = "/customer/dashboard?tab=3"}
              className="bg-gray-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-gray-700 transition-colors"
            >
              View My Orders
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default CustomerOrder;
