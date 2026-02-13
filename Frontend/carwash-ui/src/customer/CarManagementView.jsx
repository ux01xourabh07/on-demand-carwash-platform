import React, { useEffect, useState } from 'react';
import CustomerAPI from '../api/customerApi';
import { useToast } from '../components/Toast';

const CarManagementView = () => {
  const username = localStorage.getItem('username');
  const [cars, setCars] = useState([]);
  const [newCar, setNewCar] = useState({
    brand: '',
    model: '',
    licensePlate: '',
    color: '',
    image: '',
  });
  const [editingCarId, setEditingCarId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const toast = useToast();

  const fetchCars = async () => {
    try {
      const res = await CustomerAPI.get(`/customer/${username}/cars`);
      setCars(res.data);
    } catch (error) {
      toast.error('Failed to fetch cars');
    }
  };

  useEffect(() => {
    fetchCars();
  }, [username]);

  const handleInputChange = (e) => {
    setNewCar({ ...newCar, [e.target.name]: e.target.value });
  };

  const handleImageUpload = (e) => {
    e.preventDefault();
    e.stopPropagation();
    const file = e.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onloadend = () => {
      setNewCar({ ...newCar, image: reader.result });
    };
    reader.readAsDataURL(file);
  };

  const validateLicensePlate = (plate) => /^[A-Z0-9-]{5,15}$/i.test(plate);

  const handleAddOrUpdateCar = async (e) => {
    e.preventDefault();
    if (!validateLicensePlate(newCar.licensePlate)) {
      toast.warning('Invalid license plate format');
      return;
    }

    try {
      if (editingCarId) {
        await CustomerAPI.put(`/customer/${username}/cars/${editingCarId}`, {
          ...newCar,
          customerUsername: username,
        });
        toast.success('Car updated successfully');
      } else {
        await CustomerAPI.post(`/customer/${username}/cars/add`, {
          ...newCar,
          customerUsername: username,
        });
        toast.success('Car added successfully');
      }

      setNewCar({ brand: '', model: '', licensePlate: '', color: '', image: '' });
      setEditingCarId(null);
      setShowForm(false);
      fetchCars();
    } catch (error) {
      toast.error('Error saving car');
    }
  };

  const handleDeleteCar = async (carId) => {
    try {
      await CustomerAPI.delete(`/customer/${username}/cars/${carId}`);
      toast.info('Car deleted');
      fetchCars();
    } catch (error) {
      toast.error('Failed to delete car');
    }
  };

  const handleEditCar = (car) => {
    setNewCar(car);
    setEditingCarId(car.carID);
    setShowForm(true);
  };

  const handleNewCar = () => {
    setNewCar({ brand: '', model: '', licensePlate: '', color: '', image: '' });
    setEditingCarId(null);
    setShowForm(true);
  };

  return (
    <div className="p-6">
      <h2 className="text-2xl font-semibold mb-6">Your Cars</h2>

      <button
        onClick={handleNewCar}
        className="bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors mb-6"
      >
        Add New Car
      </button>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {cars.length === 0 ? (
          <p className="col-span-full text-gray-500">No cars available. Add a new car to get started.</p>
        ) : (
          cars.map((car) => (
            <div key={car.carID} className="bg-white rounded-lg shadow-sm border p-6">
              {car.image && (
                <img
                  src={car.image}
                  alt="Car"
                  className="w-24 h-24 rounded-full object-cover mx-auto mb-4"
                />
              )}
              <div className="text-center">
                <h3 className="text-lg font-semibold">{car.brand}, {car.model}</h3>
                <p className="text-gray-600">Plate: {car.licensePlate}</p>
                <p className="text-gray-600">Color: {car.color}</p>
                <button
                  onClick={() => handleEditCar(car)}
                  className="mt-3 text-blue-600 hover:text-blue-800 p-2 rounded-full hover:bg-blue-50"
                >
                  <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                  </svg>
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      {showForm && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg shadow-xl max-w-md w-full">
            <div className="p-6">
              <h3 className="text-lg font-semibold mb-4">{editingCarId ? 'Edit Car' : 'Add a New Car'}</h3>
              
              <form onSubmit={handleAddOrUpdateCar} className="space-y-4">
                <div className="grid grid-cols-2 gap-4">
                  {['brand', 'model', 'licensePlate', 'color'].map((field) => (
                    <div key={field}>
                      <label className="block text-sm font-medium text-gray-700 mb-1">
                        {field.charAt(0).toUpperCase() + field.slice(1)}
                      </label>
                      <input
                        name={field}
                        value={newCar[field]}
                        onChange={handleInputChange}
                        required
                        className="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                      />
                    </div>
                  ))}
                </div>
                
                <div>
                  <label className="block w-full bg-gray-100 text-gray-700 py-2 px-4 rounded-lg cursor-pointer hover:bg-gray-200 transition-colors text-center">
                    Upload Image
                    <input 
                      type="file" 
                      className="hidden" 
                      accept="image/*" 
                      onChange={handleImageUpload}
                      onClick={(e) => e.stopPropagation()}
                    />
                  </label>
                </div>
                
                {newCar.image && (
                  <div className="flex justify-center">
                    <img
                      src={newCar.image}
                      alt="Preview"
                      className="w-24 h-24 rounded-full object-cover"
                    />
                  </div>
                )}
              </form>
            </div>
            
            <div className="flex space-x-3 p-6 pt-0">
              <button
                onClick={() => setShowForm(false)}
                className="flex-1 bg-gray-200 text-gray-800 py-2 px-4 rounded-lg font-medium hover:bg-gray-300 transition-colors"
              >
                Cancel
              </button>
              <button
                onClick={handleAddOrUpdateCar}
                className="flex-1 bg-blue-600 text-white py-2 px-4 rounded-lg font-medium hover:bg-blue-700 transition-colors"
              >
                {editingCarId ? 'Update Car' : 'Add Car'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CarManagementView;
