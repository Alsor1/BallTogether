import React, { useEffect, useState } from "react";

interface Event {
  event_id: number;
  name: string;
  location_id: number;
  start_time: string;
  end_time: string;
  [key: string]: any;
}

const PopularEventsPage: React.FC = () => {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/events/popular")
      .then((res) => res.json())
      .then((data) => {
        setEvents(data);
        setLoading(false);
      });
  }, []);

  return (
    <div>
      <h2>Evenimente în locațiile populare</h2>
      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <ul>
          {events.map((ev) => (
            <li key={ev.event_id}>
              <b>{ev.name || `Eveniment #${ev.event_id}`}</b> (Locație #{ev.location_id})<br/>
              {ev.start_time} - {ev.end_time}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default PopularEventsPage;
