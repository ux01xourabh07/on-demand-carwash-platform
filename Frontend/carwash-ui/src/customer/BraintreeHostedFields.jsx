import React, { useEffect, useState } from 'react';
import braintree from 'braintree-web';
import { useToast } from '../components/Toast';

const BraintreeHostedFields = ({ clientToken, onPaymentSuccess }) => {
  const toast = useToast();
  const [hostedFieldsInstance, setHostedFieldsInstance] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!clientToken) return;

    braintree.client.create({ authorization: clientToken }, (err, clientInstance) => {
      if (err) {
        console.error(err);
        toast.error('Braintree client init failed');
        return;
      }

      braintree.hostedFields.create({
        client: clientInstance,
        styles: {
          input: { 'font-size': '16px', color: '#374151' },
          ':focus': { color: '#2563eb' },
          '.invalid': { color: '#dc2626' },
        },
        fields: {
          number: { selector: '#card-number', placeholder: '4111 1111 1111 1111' },
          cvv: { selector: '#cvv', placeholder: '123' },
          expirationDate: { selector: '#expiration-date', placeholder: 'MM/YY' }
        }
      }, (err, instance) => {
        if (err) {
          console.error(err);
          toast.error('Hosted fields setup failed');
          return;
        }
        setHostedFieldsInstance(instance);
        setLoading(false);
      });
    });
  }, [clientToken, showToast]);

  const handlePayment = () => {
    if (!hostedFieldsInstance) return;
    setLoading(true);
    hostedFieldsInstance.tokenize((err, payload) => {
      setLoading(false);
      if (err) {
        toast.error(`Payment failed: ${err.message}`);
      } else {
        toast.success('Payment method tokenized!');
        onPaymentSuccess(payload.nonce);
      }
    });
  };

  return (
    <div className="mt-6">
      <h3 className="text-lg font-semibold text-gray-900 mb-4">Enter Card Details</h3>

      <div className="space-y-4">
        <div id="card-number" className="border border-gray-300 p-3 rounded-lg min-h-[48px]" />
        <div id="expiration-date" className="border border-gray-300 p-3 rounded-lg min-h-[48px]" />
        <div id="cvv" className="border border-gray-300 p-3 rounded-lg min-h-[48px]" />
      </div>

      <button
        onClick={handlePayment}
        disabled={loading}
        className="w-full mt-6 bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed transition-colors flex items-center justify-center"
      >
        {loading ? (
          <div className="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin" />
        ) : (
          'Pay Now'
        )}
      </button>
    </div>
  );
};

export default BraintreeHostedFields;