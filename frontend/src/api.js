import axios from "axios";
export const api = axios.create({ baseURL: "/api", withCredentials: true });
api.defaults.xsrfCookieName = "XSRF-TOKEN";
api.defaults.xsrfHeaderName = "X-XSRF-TOKEN";
