import React, { useEffect, useState } from "react";

// The API returns an array of arrays: [user_id, full_name, email, ...]
type UserArray = [number, string, string];

interface User {
  id: number;
  fullName: string;
  email: string;
}

const ActiveHostsPage: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("http://localhost:8080/api/admin/stats/active-hosts")
      .then((res) => {
        if (!res.ok) {
          throw new Error("Network response was not ok");
        }
        return res.json();
      })
      .then((data: UserArray[]) => {
        // Map the array of arrays to an array of objects
        const formattedUsers = data.map(userArray => ({
          id: userArray[0],
          fullName: userArray[1],
          email: userArray[2]
        }));
        setUsers(formattedUsers);
        setLoading(false);
      })
      .catch(err => {
        console.error("Fetch error:", err);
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
          {users.map((user) => (
            <li key={user.id}>
              <b>{user.fullName}</b> ({user.email})
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default ActiveHostsPage;
