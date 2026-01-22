import React, { useEffect, useState } from "react";

interface Location {
  id: number;
  name: string;
}

interface Sport {
  id: number;
  name: string;
}

interface Event {
  id: number;
  sport: Sport;
  location: Location;
  startTime: string;
  endTime: string;
}

const PopularEventsPage: React.FC = () => {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("http://localhost:8080/api/admin/stats/popular-locations")
      .then((res) => {
        if (!res.ok) {
          throw new Error("Network response was not ok");
        }
        return res.json();
      })
      .then((data) => {
        setEvents(data);
        setLoading(false);
      })
      .catch(err => {
        console.error("Fetch error:", err);
        setLoading(false);
      });
  }, []);

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString();
  };

  return (
    <div>
      <h2>Evenimente în locațiile populare</h2>
      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <ul>
          {events.map((event) => (
            <li key={event.id}>
              <b>{event.sport.name} la {event.location.name}</b><br/>
              De la: {formatDate(event.startTime)} <br/>
              Până la: {formatDate(event.endTime)}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default PopularEventsPage;
