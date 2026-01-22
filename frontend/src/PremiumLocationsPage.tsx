import React, { useEffect, useState } from "react";

interface Location {
  location_id: number;
  name: string;
  address: string;
  price_per_hour: number;
  capacity: number;
  latitude: number;
  longitude: number;
  image_url: string;
}

const PremiumLocationsPage: React.FC = () => {
  const [locations, setLocations] = useState<Location[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/locations/premium")
      .then((res) => res.json())
      .then((data) => {
        setLocations(data);
        setLoading(false);
      });
  }, []);

  return (
    <div>
      <h2>Locații cu preț peste medie</h2>
      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <ul>
          {locations.map((loc) => (
            <li key={loc.location_id}>
              <b>{loc.name}</b> - {loc.address} ({loc.price_per_hour} lei/oră)
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default PremiumLocationsPage;
