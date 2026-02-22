import { Line, Bar, Doughnut } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler,
} from 'chart.js';
import '../styles/TrendChart.css';

ChartJS.register(
  CategoryScale, LinearScale, PointElement, LineElement,
  BarElement, ArcElement, Title, Tooltip, Legend, Filler
);

const COLORS = [
  '#6366f1', '#8b5cf6', '#a855f7', '#d946ef',
  '#ec4899', '#f43f5e', '#f97316', '#eab308',
  '#22c55e', '#14b8a6',
];

export function DailyChart({ data }) {
  if (!data) return null;

  const chartData = {
    labels: data.labels,
    datasets: [{
      label: 'Apps Launched',
      data: data.values,
      borderColor: '#6366f1',
      backgroundColor: 'rgba(99, 102, 241, 0.1)',
      fill: true,
      tension: 0.3,
    }],
  };

  const options = {
    responsive: true,
    plugins: {
      legend: { display: false },
      title: { display: true, text: 'Daily App Launches (Last 30 Days)', font: { size: 16 } },
    },
    scales: {
      y: { beginAtZero: true, ticks: { stepSize: 1 } },
    },
  };

  return (
    <div className="chart-container">
      <Line data={chartData} options={options} />
    </div>
  );
}

export function CategoryChart({ data }) {
  if (!data) return null;

  const chartData = {
    labels: data.labels,
    datasets: [{
      data: data.values,
      backgroundColor: COLORS.slice(0, data.labels.length),
    }],
  };

  const options = {
    responsive: true,
    plugins: {
      title: { display: true, text: 'Apps by Category', font: { size: 16 } },
    },
  };

  return (
    <div className="chart-container chart-container-small">
      <Doughnut data={chartData} options={options} />
    </div>
  );
}

export function SourceChart({ data }) {
  if (!data) return null;

  const chartData = {
    labels: data.labels,
    datasets: [{
      label: 'Apps',
      data: data.values,
      backgroundColor: ['#f97316', '#6366f1', '#22c55e'],
    }],
  };

  const options = {
    responsive: true,
    plugins: {
      legend: { display: false },
      title: { display: true, text: 'Apps by Source', font: { size: 16 } },
    },
    scales: {
      y: { beginAtZero: true, ticks: { stepSize: 1 } },
    },
  };

  return (
    <div className="chart-container chart-container-small">
      <Bar data={chartData} options={options} />
    </div>
  );
}
