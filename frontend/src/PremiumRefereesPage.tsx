import React, { useEffect, useState } from "react";

interface Referee {
  referee_id: number;
  full_name?: string;
  rate_per_hour: number;
  [key: string]: any;
}

const PremiumRefereesPage: React.FC = () => {
  const [referees, setReferees] = useState<Referee[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/referees/premium")
      .then((res) => res.json())
      .then((data) => {
        setReferees(data);
        setLoading(false);
      });
  }, []);

  return (
    <div>
      <h2>Arbitri cu tarif peste medie</h2>
      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <ul>
          {referees.map((r) => (
            <li key={r.referee_id}>
              <b>{r.full_name || `Arbitru #${r.referee_id}`}</b> - {r.rate_per_hour} lei/oră
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default PremiumRefereesPage;
