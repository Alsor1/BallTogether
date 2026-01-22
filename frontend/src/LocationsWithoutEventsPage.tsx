import React, { useState } from "react";

interface Location {
  location_id: number;
  name: string;
  address: string;
  capacity: number;
}

const LocationsWithoutEventsPage: React.FC = () => {
  const [year, setYear] = useState<number>(new Date().getFullYear());
  const [month, setMonth] = useState<number>(new Date().getMonth() + 1);
  const [locations, setLocations] = useState<Location[]>([]);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);

  const handleSearch = () => {
    setLoading(true);
    setSearched(true);
    fetch(`/api/locations/without-events?year=${year}&month=${month}`)
      .then((res) => res.json())
      .then((data) => {
        setLocations(data);
        setLoading(false);
      })
      .catch(() => setLoading(false));
  };

  return (
    <div>
      <h2>Locații fără evenimente într-o lună/an</h2>
      <div>
        <input type="number" value={year} onChange={e => setYear(Number(e.target.value))} placeholder="An" />
        <input type="number" value={month} min={1} max={12} onChange={e => setMonth(Number(e.target.value))} placeholder="Lună" />
        <button onClick={handleSearch} disabled={loading}>{loading ? "Caută..." : "Caută"}</button>
      </div>
      {searched && (
        <ul>
          {locations.length === 0 ? <li>Nicio locație găsită.</li> : locations.map(loc => (
            <li key={loc.location_id}>
              {loc.name} ({loc.address}) - capacitate: {loc.capacity}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default LocationsWithoutEventsPage;
