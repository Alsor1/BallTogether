import React, { useEffect, useState } from "react";

interface User {
  user_id: number;
  full_name: string;
  email: string;
  [key: string]: any;
}

const ActiveHostsPage: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/users/active-hosts")
      .then((res) => res.json())
      .then((data) => {
        setUsers(data);
        setLoading(false);
      });
  }, []);

  return (
    <div>
      <h2>Gazde active (utilizatori fideli)</h2>
      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <ul>
          {users.map((u) => (
            <li key={u.user_id}>
              <b>{u.full_name}</b> ({u.email})
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default ActiveHostsPage;
