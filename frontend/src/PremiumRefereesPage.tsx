import React, { useEffect, useState } from "react";

interface User {
  id: number;
  fullName: string;
}

interface Referee {
  id: number;
  user: User;
  ratePerHour: number;
}

const PremiumRefereesPage: React.FC = () => {
  const [referees, setReferees] = useState<Referee[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("http://localhost:8080/api/admin/stats/referees-above-average")
      .then((res) => {
        if (!res.ok) {
          throw new Error("Network response was not ok");
        }
        return res.json();
      })
      .then((data) => {
        setReferees(data);
        setLoading(false);
      })
      .catch(err => {
        console.error("Fetch error:", err);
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
          {referees.map((referee) => (
            <li key={referee.id}>
              <b>{referee.user.fullName}</b> - {referee.ratePerHour} lei/oră
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default PremiumRefereesPage;
