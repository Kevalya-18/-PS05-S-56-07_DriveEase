import { useNavigate } from "react-router-dom";

function Home() {
  const navigate = useNavigate();

  const scrollTo = (id) => {
    document
      .getElementById(id)
      ?.scrollIntoView({
        behavior: "smooth",
      });
  };

  return (
    <div className="home">

      {/* ================= NAVBAR ================= */}

      <nav className="navbar">

        <div
          className="logo"
          onClick={() => {
            window.scrollTo({
              top: 0,
              behavior: "smooth",
            });
          }}
        >
          DriveEase
        </div>

        <div className="nav-links">

          <button
            className="nav-link-button"
            onClick={() => scrollTo("home")}
          >
            Home
          </button>

          <button
            className="nav-link-button"
            onClick={() => scrollTo("vehicles")}
          >
            Vehicles
          </button>

          <button
            className="nav-link-button"
            onClick={() => scrollTo("about")}
          >
            About
          </button>

          <button
            className="nav-login-button"
            onClick={() => navigate("/login")}
          >
            Login
          </button>

        </div>

      </nav>

      {/* ================= HERO ================= */}

      <main
        className="hero"
        id="home"
      >

        <div className="hero-content">

          <p className="hero-label">
            YOUR JOURNEY, OUR PRIORITY
          </p>

          <h1>
            Rent the right vehicle
            <br />
            for your journey.
          </h1>

          <p className="hero-description">
            DriveEase makes vehicle rental simple,
            transparent, and convenient. Discover
            vehicles, compare prices, and book your
            ride through one secure platform.
          </p>

          <div className="hero-buttons">

            <button
              className="primary-button"
              onClick={() => scrollTo("vehicles")}
            >
              Explore Vehicles
            </button>

            <button
              className="secondary-button"
              onClick={() => scrollTo("about")}
            >
              Learn More
            </button>

          </div>

        </div>

        <div className="hero-card">

          <div className="car-placeholder">
            🚗
          </div>

          <div className="card-content">

            <span>
              DriveEase
            </span>

            <h2>
              Find your perfect ride
            </h2>

            <p>
              Reliable vehicles for every journey.
            </p>

          </div>

        </div>

      </main>

      {/* ================= VEHICLES ================= */}

      <section
        className="public-vehicles-section"
        id="vehicles"
      >

        <div className="public-section-header">

          <p className="hero-label">
            EXPLORE OUR VEHICLES
          </p>

          <h2>
            Find a vehicle that fits your journey.
          </h2>

          <p>
            Sign in to browse available vehicles,
            compare rental prices, and make bookings.
          </p>

        </div>

        <div className="public-loading">

          <div className="car-placeholder-small">
            🚗
          </div>

          <h3>
            Login to browse vehicles
          </h3>

          <p>
            Please sign in to your DriveEase account
            to explore vehicles and make a booking.
          </p>

          <button
            className="dashboard-primary-button"
            onClick={() => navigate("/login")}
          >
            Login to Browse
          </button>

        </div>

      </section>

      {/* ================= HOW IT WORKS ================= */}

      <section className="how-it-works">

        <div className="public-section-header">

          <p className="hero-label">
            HOW DRIVE EASE WORKS
          </p>

          <h2>
            Renting a vehicle made simple.
          </h2>

        </div>

        <div className="steps-grid">

          <div className="step-card">

            <span className="step-number">
              01
            </span>

            <h3>
              Explore
            </h3>

            <p>
              Browse available vehicles and check
              their type, pricing, and availability.
            </p>

          </div>

          <div className="step-card">

            <span className="step-number">
              02
            </span>

            <h3>
              Book
            </h3>

            <p>
              Select your vehicle and rental dates,
              then submit your booking request.
            </p>

          </div>

          <div className="step-card">

            <span className="step-number">
              03
            </span>

            <h3>
              Drive
            </h3>

            <p>
              Once your booking is confirmed, you
              can proceed with your rental journey.
            </p>

          </div>

        </div>

      </section>

      {/* ================= WHY DRIVE EASE ================= */}

      <section className="why-driveease">

        <div className="why-content">

          <p className="hero-label">
            WHY DRIVE EASE
          </p>

          <h2>
            One platform for customers,
            owners, and rental operations.
          </h2>

          <p>
            DriveEase brings the different parts of
            vehicle rental together in one platform.
            Customers can discover and request
            vehicles, owners can manage their
            vehicles and booking requests, and
            staff and administrators can oversee
            platform operations.
          </p>

        </div>

        <div className="why-grid">

          <div className="why-card">

            <div className="why-icon">
              👤
            </div>

            <h3>
              For Customers
            </h3>

            <p>
              Find suitable vehicles, check pricing,
              choose rental dates, and manage bookings
              from your account.
            </p>

          </div>

          <div className="why-card">

            <div className="why-icon">
              🚗
            </div>

            <h3>
              For Vehicle Owners
            </h3>

            <p>
              Register vehicles, manage availability,
              and respond to customer booking requests.
            </p>

          </div>

          <div className="why-card">

            <div className="why-icon">
              ⚙️
            </div>

            <h3>
              For Operations
            </h3>

            <p>
              Staff and administrators can monitor
              vehicles, bookings, users, and platform
              activity.
            </p>

          </div>

        </div>

      </section>

      {/* ================= ABOUT ================= */}

      <section
        id="about"
        className="about-section"
      >

        <div className="about-content">

          <p className="hero-label">
            ABOUT DRIVE EASE
          </p>

          <h2>
            Making vehicle rental easier for everyone.
          </h2>

          <p>
            DriveEase is a vehicle rental management
            platform designed to connect customers
            with vehicle owners through a simple
            digital experience.
          </p>

          <p>
            Instead of depending on complicated
            booking processes, customers can discover
            vehicles, view rental prices, select
            dates, and submit booking requests from
            one place.
          </p>

          <p>
            Vehicle owners get their own platform
            where they can register vehicles, manage
            availability, and respond to rental
            requests. Staff and administrators can
            manage the overall platform and monitor
            its operations.
          </p>

          <div className="about-highlights">

            <div>
              <strong>
                Simple
              </strong>

              <span>
                Easy-to-understand rental process
              </span>
            </div>

            <div>
              <strong>
                Connected
              </strong>

              <span>
                Customers and vehicle owners on one platform
              </span>
            </div>

            <div>
              <strong>
                Secure
              </strong>

              <span>
                Role-based access and authentication
              </span>
            </div>

          </div>

        </div>

      </section>

      {/* ================= CTA ================= */}

      <section className="final-cta">

        <p className="hero-label">
          READY TO GET STARTED?
        </p>

        <h2>
          Your next journey starts here.
        </h2>

        <p>
          Create your DriveEase account and
          start exploring vehicles.
        </p>

        <button
          className="primary-button"
          onClick={() => navigate("/register")}
        >
          Create Account
        </button>

      </section>

    </div>
  );
}

export default Home;