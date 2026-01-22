import React, { useEffect, useState } from "react";

interface Location {
  id: number;
  name: string;
  address: string;
  price: number;
}

const PremiumLocationsPage: React.FC = () => {
  const [locations, setLocations] = useState<Location[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // URL corectat către AdminController
    fetch("http://localhost:8080/api/admin/stats/locations-above-average")
      .then((res) => res.json())
      .then((data) => {
        setLocations(data);
        setLoading(false);
      })
      .catch(err => console.error(err));
  }, []);

  return (
    <div>
      <h2>Locații cu preț peste medie</h2>
      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <ul>
          {locations.map((loc) => (
            <li key={loc.id}>
              <b>{loc.name}</b> - {loc.address} ({loc.price} lei/oră)
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default PremiumLocationsPage;