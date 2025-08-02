import React, { useEffect, useState } from 'react';
import './OBody.css';
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer
} from 'recharts';
import { TrendingUp } from 'lucide-react';
import axios from 'axios';

const OBody = () => {
  const [chartData, setChartData] = useState([]);

  useEffect(() => {
    // Gọi 2 API song song
    const fetchData = async () => {
      try {
        const [testsRes, consultsRes] = await Promise.all([
          axios.get('http://localhost:8080/api/admin/statistics/monthly'),
          axios.get('http://localhost:8080/api/admin/statistics/monthly-consultations')
        ]);

        const tests = testsRes.data;         // [{month, count}]
        const consults = consultsRes.data;   // [{month, total}]

        // Gộp dữ liệu dựa theo month
        const merged = tests.map((t) => {
          const consultItem = consults.find((c) => c.month === t.month);
          return {
            name: t.month,
            tests: t.count,
            consults: consultItem ? consultItem.total : 0,
          };
        });

        setChartData(merged);
      } catch (err) {
        console.error('❌ Lỗi khi load dữ liệu:', err);
      }
    };

    fetchData();
  }, []);

  return (
    <div className="obody-card">
      <div className="obody-header">
        <TrendingUp size={20} className="obody-icon" />
        <div>
          <h3 className="obody-title">Thống kê theo tháng</h3>
          <p className="obody-subtitle">Số lượng xét nghiệm và tư vấn trong 6 tháng qua</p>
        </div>
      </div>
      <div className="obody-chart">
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="name" />
            <YAxis allowDecimals={false} />
            <Tooltip />
            <Line type="monotone" dataKey="tests" stroke="#10b981" strokeWidth={2} dot={{ r: 4 }} />
            <Line type="monotone" dataKey="consults" stroke="#3b82f6" strokeWidth={2} dot={{ r: 4 }} />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
};

export default OBody;
