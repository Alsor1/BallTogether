import React, { useState } from 'react';
import './FieldsPage.css';

// The API returns an array: [location_id, name, address, total_hours_booked]
type TopLocationResult = [number, string, string, number];

interface TopLocation {
    id: number;
    name: string;
    address: string;
    totalHours: number;
}

const TopLocationsByMonthPage: React.FC = () => {
    const [year, setYear] = useState<number>(new Date().getFullYear());
    const [month, setMonth] = useState<number>(new Date().getMonth() + 1);
    const [locations, setLocations] = useState<TopLocation[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [searched, setSearched] = useState(false);

    const handleSearch = () => {
        setLoading(true);
        setError(null);
        setLocations([]);
        setSearched(true);

        fetch(`http://localhost:8080/api/admin/stats/top-locations-by-month?year=${year}&month=${month}`)
            .then(res => {
                if (!res.ok) {
                    throw new Error('Network response was not ok');
                }
                return res.json();
            })
            .then((data: TopLocationResult[]) => {
                const formattedLocations = data.map(loc => ({
                    id: loc[0],
                    name: loc[1],
                    address: loc[2],
                    totalHours: Math.round(loc[3] * 100) / 100 // Round to 2 decimal places
                }));
                setLocations(formattedLocations);
            })
            .catch(err => {
                setError('Failed to fetch data. Please check the year and month and try again.');
                console.error("Fetch error:", err);
            })
            .finally(() => {
                setLoading(false);
            });
    };

    return (
        <div className="fields-page-container">
            <h1>Top 5 Locații pe Lună (după ore rezervate)</h1>
            <div className="search-bar" style={{ marginBottom: '20px', display: 'flex', gap: '10px', alignItems: 'center' }}>
                <input
                    type="number"
                    value={year}
                    onChange={(e) => setYear(parseInt(e.target.value, 10))}
                    placeholder="An"
                    style={{ padding: '8px' }}
                />
                <input
                    type="number"
                    value={month}
                    onChange={(e) => setMonth(parseInt(e.target.value, 10))}
                    placeholder="Lună"
                    min="1"
                    max="12"
                    style={{ padding: '8px' }}
                />
                <button onClick={handleSearch} disabled={loading} style={{ padding: '8px 12px' }}>
                    {loading ? 'Se caută...' : 'Caută'}
                </button>
            </div>

            {error && <p style={{ color: 'red' }}>{error}</p>}

            {searched && !loading && locations.length > 0 && (
                <div>
                    <h2>Rezultate pentru {month}/{year}</h2>
                    <ol>
                        {locations.map(loc => (
                            <li key={loc.id} style={{ marginBottom: '10px' }}>
                                <b>{loc.name}</b> ({loc.address})
                                <br />
                                <span>Ore totale rezervate: <b>{loc.totalHours}</b></span>
                            </li>
                        ))}
                    </ol>
                </div>
            )}

            {searched && !loading && !error && locations.length === 0 && (
                <p>Nu s-au găsit date pentru luna și anul selectat.</p>
            )}
        </div>
    );
};

export default TopLocationsByMonthPage;