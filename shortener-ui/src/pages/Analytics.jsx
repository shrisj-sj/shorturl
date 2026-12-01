import { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid, ResponsiveContainer, BarChart, Bar } from "recharts";
import api from "../api";

function Breakdown({ title, data }) {
  return (
    <div className="panel">
      <h4>{title}</h4>
      <ResponsiveContainer width="100%" height={200}>
        <BarChart data={data}>
          <XAxis dataKey="label" /><YAxis allowDecimals={false} /><Tooltip />
          <Bar dataKey="total" fill="#4f46e5" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

export default function Analytics() {
  const { id } = useParams();
  const [data, setData] = useState(null);

  useEffect(() => {
    const load = () => api.get(`/api/analytics/${id}`).then((r) => setData(r.data));
    load();
    const t = setInterval(load, 5000);
    return () => clearInterval(t);
  }, [id]);

  if (!data) return <p>Loading...</p>;

  return (
    <>
      <Link to="/">← Back</Link>
      <h2>Total clicks: {data.totalClicks}</h2>
      <div className="panel">
        <h4>Clicks, last 30 days</h4>
        <ResponsiveContainer width="100%" height={260}>
          <LineChart data={data.daily}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="day" /><YAxis allowDecimals={false} /><Tooltip />
            <Line type="monotone" dataKey="total" stroke="#4f46e5" strokeWidth={2} />
          </LineChart>
        </ResponsiveContainer>
      </div>
      <div className="grid3">
        <Breakdown title="Devices" data={data.devices} />
        <Breakdown title="Browsers" data={data.browsers} />
        <Breakdown title="Referrers" data={data.referrers} />
      </div>
    </>
  );
}