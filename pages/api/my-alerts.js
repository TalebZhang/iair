import { getCityData, prisma } from "../../services/data";
import { getSessionUserId } from "../../services/user";

export default async function handler(req, res) {
  const userId = getSessionUserId({ req, res });
  if (!userId) return res.status(401).end();
  const limit = await prisma.setting.findUnique({ where: { userId } });
  const favorites = await prisma.favorite.findMany({
    where: { userId },
    include: { city: true },
  });
  const alerts = [];
  for (const { city } of favorites) {
    const { id, name, data } = await getCityData(city.countryCode, city.slug);
    if (
      (limit?.maxAqi != null && data.aqi > limit.maxAqi) ||
      (limit?.maxPm25 != null && data.pm25 > limit.maxPm25)
    ) {
      alerts.push({
        id,
        title: `${name}: AQI ${data.aqi}`,
        body: `PM2.5 is ${data.pm25} µg/m³`,
      });
    }
  }
  res.json(alerts);
}
