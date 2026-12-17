import axios from "axios";
export const api = axios.create({ baseURL: "/api", withCredentials: true });
api.defaults.xsrfCookieName = "XSRF-TOKEN";
api.defaults.xsrfHeaderName = "X-XSRF-TOKEN";

// Fetch a CSRF cookie before the first change request if the app has not loaded it yet.
api.interceptors.request.use(async (config) => {
  const method = config.method?.toLowerCase();
  const changesData = !["get", "head", "options"].includes(method);
  const hasCsrfCookie = document.cookie
    .split(";")
    .some((cookie) => cookie.trim().startsWith("XSRF-TOKEN="));

  if (changesData && !hasCsrfCookie) {
    await api.get("/csrf");
  }

  return config;
});
