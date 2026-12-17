import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { api } from "./api";
function Header() {
  return (
    <header>
      <Link className="logo" to="/">
        AutoSalvage<span>.</span>
      </Link>
      <nav>
        <Link to="/">Browse cars</Link>
        <Link to="/dashboard">My dashboard</Link>
        <Link to="/login">Sign in</Link>
      </nav>
      <Link className="sell" to="/sell">
        Sell your car
      </Link>
    </header>
  );
}
function Marketplace() {
  const [cars, setCars] = useState([]),
    [query, setQuery] = useState(""),
    [filters, setFilters] = useState({
      fuel: "",
      transmission: "",
      minPrice: "",
      maxPrice: "",
      sort: "",
    }),
    [error, setError] = useState("");
  const load = () => {
    const params = new URLSearchParams(
      Object.fromEntries(
        Object.entries({ search: query, ...filters }).filter(([, v]) => v),
      ),
    );
    api
      .get(`/cars?${params}`)
      .then((r) => {
        setCars(r.data);
        setError("");
      })
      .catch(() =>
        setError(
          "Could not load listings. Start the API and check your database connection.",
        ),
      );
  };
  useEffect(() => {
    load();
  }, []);
  function update(e) {
    setFilters({ ...filters, [e.target.name]: e.target.value });
  }
  return (
    <>
      <section className="hero">
        <p className="eyebrow">A BETTER WAY TO BUY USED</p>
        <h1>
          Find a car that
          <br />
          feels like <i>your next one.</i>
        </h1>
        <p>Thoughtfully listed cars, with an inspection before you commit.</p>
        <form
          className="search"
          onSubmit={(e) => {
            e.preventDefault();
            load();
          }}
        >
          <span>⌕</span>
          <input
            placeholder="Try Toyota, Kochi, or something else"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          <button>Search</button>
        </form>
        <small>
          Browse with confidence. Meet the seller. See the car for yourself.
        </small>
      </section>
      <section className="inventory">
        <div className="section-head">
          <div>
            <p className="eyebrow">THE MARKETPLACE</p>
            <h2>Cars worth a closer look</h2>
          </div>
          <span>{cars.length} listings</span>
        </div>
        <form
          className="filter-row"
          onSubmit={(e) => {
            e.preventDefault();
            load();
          }}
        >
          <select name="fuel" value={filters.fuel} onChange={update}>
            <option value="">Any fuel</option>
            {["Petrol", "Diesel", "Electric", "Hybrid"].map((v) => (
              <option key={v}>{v}</option>
            ))}
          </select>
          <select
            name="transmission"
            value={filters.transmission}
            onChange={update}
          >
            <option value="">Any transmission</option>
            {["Manual", "Automatic"].map((v) => (
              <option key={v}>{v}</option>
            ))}
          </select>
          <input
            name="minPrice"
            value={filters.minPrice}
            onChange={update}
            placeholder="Min price"
            type="number"
          />
          <input
            name="maxPrice"
            value={filters.maxPrice}
            onChange={update}
            placeholder="Max price"
            type="number"
          />
          <select name="sort" value={filters.sort} onChange={update}>
            <option value="">Recently listed</option>
            <option value="price-asc">Price: low to high</option>
            <option value="price-desc">Price: high to low</option>
          </select>
          <button>Apply filters</button>
        </form>
        {error && <p>{error}</p>}
        <div className="grid">
          {cars.map((car) => (
            <article className="card" key={car.id}>
              <img
                src={
                  car.imageUrl ||
                  "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=900&q=80"
                }
                alt={car.title}
              />
              <div className="card-body">
                <div className="car-heading">
                  <h3>
                    {car.brand} {car.title}
                  </h3>
                  <b>₹{Number(car.price).toLocaleString("en-IN")}</b>
                </div>
                <p>
                  {car.year} · {car.kilometersDriven.toLocaleString()} km ·{" "}
                  {car.transmission}
                </p>
                <div className="card-foot">
                  <span>{car.location}</span>
                  <Link to={`/cars/${car.id}`}>View car ↗</Link>
                </div>
              </div>
            </article>
          ))}
        </div>
        {!error && cars.length === 0 && <p>No cars match those filters yet.</p>}
      </section>
      <section className="about">
        <p className="eyebrow">NO RUSH. NO GUESSWORK.</p>
        <h2>See it. Drive it. Decide.</h2>
        <p>
          Found something you like? Request an inspection and coordinate with
          the seller before making your decision.
        </p>
      </section>
    </>
  );
}
function AuthPage() {
  const { pathname } = useLocation();
  const register = pathname === "/register";
  const [error, setError] = useState(""),
    navigate = useNavigate();
  async function submit(e) {
    e.preventDefault();
    const f = new FormData(e.currentTarget);
    try {
      await api.post(
        `/auth/${register ? "register" : "login"}`,
        Object.fromEntries(f),
      );
      navigate("/dashboard");
    } catch (err) {
      setError(
        err.response?.data?.error || "Could not sign in. Please try again.",
      );
    }
  }
  return (
    <main className="form-page">
      <p className="eyebrow">WELCOME TO AUTOSALVAGE</p>
      <h1>{register ? "Create an account" : "Good to see you again"}</h1>
      <form onSubmit={submit}>
        {register && <input name="name" required placeholder="Your name" />}
        <input name="email" type="email" required placeholder="Email address" />
        <input
          name="password"
          type="password"
          minLength="8"
          required
          placeholder="Password (at least 8 characters)"
        />
        <button>{register ? "Create account" : "Sign in"}</button>
        {error && <p className="error">{error}</p>}
      </form>
      <p>
        {register ? "Already have an account?" : "New to AutoSalvage?"}{" "}
        <Link className="link-button" to={register ? "/login" : "/register"}>
          {register ? "Sign in" : "Create account"}
        </Link>
      </p>
    </main>
  );
}
function ListingForm() {
  const navigate = useNavigate(),
    [error, setError] = useState("");
  async function submit(e) {
    e.preventDefault();
    const d = Object.fromEntries(new FormData(e.currentTarget));
    d.year = +d.year;
    d.price = +d.price;
    d.kilometersDriven = +d.kilometersDriven;
    try {
      await api.post("/cars", d);
      navigate("/dashboard");
    } catch (err) {
      setError(
        err.response?.data?.error || "Please sign in before listing a car.",
      );
    }
  }
  return (
    <main className="form-page wide">
      <p className="eyebrow">SELL WITH CONFIDENCE</p>
      <h1>Tell us about your car</h1>
      <form className="fields" onSubmit={submit}>
        {[
          ["title", "Model"],
          ["brand", "Brand"],
          ["year", "Year"],
          ["price", "Price in ₹"],
          ["fuelType", "Fuel type"],
          ["transmission", "Transmission"],
          ["kilometersDriven", "Kilometres driven"],
          ["location", "Location"],
          ["imageUrl", "Photo URL"],
        ].map(([name, label]) => (
          <label key={name}>
            {label}
            {name === "fuelType" ? (
              <select name={name} required defaultValue="">
                <option value="" disabled>
                  Choose fuel type
                </option>
                {["Petrol", "Diesel", "Electric", "Hybrid"].map((fuel) => (
                  <option key={fuel}>{fuel}</option>
                ))}
              </select>
            ) : name === "transmission" ? (
              <select name={name} required defaultValue="">
                <option value="" disabled>
                  Choose transmission
                </option>
                {["Manual", "Automatic"].map((type) => (
                  <option key={type}>{type}</option>
                ))}
              </select>
            ) : (
              <input
                name={name}
                type={
                  name === "imageUrl"
                    ? "url"
                    : ["year", "price", "kilometersDriven"].includes(name)
                      ? "number"
                      : "text"
                }
                min={name === "year" ? 1950 : name === "price" ? 1 : 0}
                max={name === "year" ? new Date().getFullYear() + 1 : undefined}
                required={name !== "imageUrl"}
              />
            )}
          </label>
        ))}
        <label className="full">
          Description
          <textarea name="description" required rows="4" />
        </label>
        <button className="full">Publish listing</button>
      </form>
      {error && <p className="error">{error}</p>}
    </main>
  );
}
function CarDetail() {
  const { id } = useParams(),
    [car, setCar] = useState(null),
    [error, setError] = useState(""),
    [loadError, setLoadError] = useState(""),
    [slots, setSlots] = useState([]),
    [date, setDate] = useState(""),
    [slot, setSlot] = useState("");
  useEffect(() => {
    setCar(null);
    setLoadError("");
    api
      .get(`/cars/${id}`)
      .then((r) => setCar(r.data))
      .catch(() => setLoadError("We couldn't find that car listing."));
    api
      .get("/inspections/slots")
      .then((r) => setSlots(r.data))
      .catch(() => {});
  }, [id]);
  async function book() {
    try {
      await api.post("/inspections", {
        carId: +id,
        inspectionDate: date,
        timeSlot: slot,
      });
      setError("Request sent. You can follow its status in your dashboard.");
    } catch (e) {
      setError(
        e.response?.data?.error || "Please sign in to request an inspection.",
      );
    }
  }
  if (loadError) {
    return (
      <main className="form-page">
        <p>{loadError}</p>
        <Link to="/">Return to the marketplace</Link>
      </main>
    );
  }
  if (!car)
    return (
      <main className="form-page">
        <p>Loading car…</p>
      </main>
    );
  return (
    <main className="detail">
      <img
        src={
          car.imageUrl ||
          "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=1200&q=80"
        }
        alt={car.title}
      />
      <section>
        <p className="eyebrow">{car.location}</p>
        <h1>
          {car.brand} {car.title}
        </h1>
        <h2>₹{Number(car.price).toLocaleString("en-IN")}</h2>
        <p>
          {car.year} · {car.fuelType} · {car.transmission} ·{" "}
          {car.kilometersDriven.toLocaleString()} km
        </p>
        <p>{car.description}</p>
        <h3>Request an inspection</h3>
        <input
          type="date"
          min={new Date().toISOString().slice(0, 10)}
          value={date}
          onChange={(e) => setDate(e.target.value)}
        />
        <select value={slot} onChange={(e) => setSlot(e.target.value)}>
          <option value="">Choose a time</option>
          {slots.map((s) => (
            <option key={s}>{s}</option>
          ))}
        </select>
        <button
          disabled={!date || !slot || car.status !== "AVAILABLE"}
          onClick={book}
        >
          Request inspection
        </button>
        {error && <p>{error}</p>}
      </section>
    </main>
  );
}
function Dashboard() {
  const [bookings, setBookings] = useState([]),
    [listings, setListings] = useState([]),
    [requests, setRequests] = useState([]),
    [error, setError] = useState("");
  const load = () =>
    Promise.all([
      api.get("/inspections/my"),
      api.get("/cars/my"),
      api.get("/inspections/seller"),
    ])
      .then(([b, c, r]) => {
        setBookings(b.data);
        setListings(c.data);
        setRequests(r.data);
      })
      .catch(() => setError("Sign in to view your dashboard."));
  useEffect(() => {
    load();
  }, []);
  async function act(url, method = "patch", data) {
    await api[method](url, data);
    load();
  }
  return (
    <main className="dashboard">
      <p className="eyebrow">YOUR AUTOSALVAGE</p>
      <h1>My dashboard</h1>
      {error && (
        <p>
          {error} <Link to="/login">Sign in</Link>
        </p>
      )}
      <h2>My listings</h2>
      <div className="rows">
        {listings.map((c) => (
          <div key={c.id}>
            <Link to={`/cars/${c.id}`}>
              {c.brand} {c.title}
            </Link>
            <span>{c.status}</span>
            {c.status === "AVAILABLE" && (
              <button onClick={() => act(`/cars/${c.id}/sold`)}>
                Mark sold
              </button>
            )}
            <button onClick={() => act(`/cars/${c.id}`, "delete")}>
              Archive
            </button>
          </div>
        ))}
      </div>
      <h2>Inspection requests for your cars</h2>
      <BookingRows items={requests} seller act={act} />
      <h2>My inspection bookings</h2>
      <BookingRows items={bookings} act={act} />
      <button
        className="link-button"
        onClick={async () => {
          await api.post("/auth/logout");
          location.href = "/";
        }}
      >
        Sign out
      </button>
    </main>
  );
}
function BookingRows({ items, seller, act }) {
  return (
    <div className="rows">
      {items.map((b) => (
        <div key={b.id}>
          <span>
            {b.car.brand} {b.car.title} · {b.inspectionDate} at {b.timeSlot}
          </span>
          <b>{b.status}</b>
          {seller && b.status === "PENDING" && (
            <>
              <button
                onClick={() =>
                  act(`/inspections/${b.id}/decision`, "patch", {
                    status: "CONFIRMED",
                  })
                }
              >
                Confirm
              </button>
              <button
                onClick={() =>
                  act(`/inspections/${b.id}/decision`, "patch", {
                    status: "CANCELLED",
                  })
                }
              >
                Cancel
              </button>
            </>
          )}
          {!seller && b.status === "PENDING" && (
            <button onClick={() => act(`/inspections/${b.id}/cancel`)}>
              Cancel request
            </button>
          )}
        </div>
      ))}
    </div>
  );
}
export default function App() {
  const location = useLocation();
  useEffect(() => {
    api.get("/csrf").catch(() => {});
  }, []);
  const page = location.pathname;
  return (
    <>
      <Header />
      {page === "/login" || page === "/register" ? (
        <AuthPage />
      ) : page === "/sell" ? (
        <ListingForm />
      ) : page === "/dashboard" ? (
        <Dashboard />
      ) : page.startsWith("/cars/") ? (
        <CarDetail />
      ) : (
        <Marketplace />
      )}
      <footer>
        <span className="logo">
          AutoSalvage<span>.</span>
        </span>
        <small>Made for the next good drive.</small>
      </footer>
    </>
  );
}
