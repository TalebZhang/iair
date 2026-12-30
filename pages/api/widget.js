import { getCookie } from "cookies-next";
import { getCityData, prisma } from "../../services/data";
import { getUserId } from "../../services/user";
import { getAqiLevel } from "../../services/aqi";

export default async function handler(req, res) {
  const userId = getUserId({ req, res });
  const favorite = await prisma.favorite.findFirst({
    where: { userId },
    include: { city: true },
  });
  let [cc, slug] = String(getCookie("iair-mycity", { req, res }) || "")
    .split("/")
    .filter(Boolean);
  if (favorite) ({ countryCode: cc, slug } = favorite.city);
  if (!cc || !slug) return res.status(404).end();

  const city = await getCityData(cc.toUpperCase(), slug);
  if (!city) return res.status(404).end();
  const { data } = city;
  const level = getAqiLevel(data.aqi);
  res.json({
    name: city.name,
    aqi: data.aqi,
    label: level.label,
    color: level.color,
    pm25: `PM2.5  ${data.pm25} µg/m³`,
    weather: `${Math.round(data.temperature - 273.15)}°C   ${Math.round(data.windSpeed * 3.6)} km/h   ${data.humidity}%`,
  });
}
