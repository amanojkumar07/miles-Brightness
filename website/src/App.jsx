import React, { useEffect, useState } from 'react';

const NAV_ITEMS = [
  { id: 'home', label: 'Home' },
  { id: 'features', label: 'Features' },
  { id: 'how-it-works', label: 'How It Works' },
  { id: 'download', label: 'Download' },
  { id: 'permissions', label: 'Permissions & Privacy' },
  { id: 'about', label: 'About' }
];

const APK_DOWNLOAD_URL = '/downloads/app-debug.apk';

function InteractivePhoneMockup() {
  const [brightness, setBrightness] = useState(55);
  const [extraDim, setExtraDim] = useState(true);
  const [dimIntensity, setDimIntensity] = useState(35);
  const [preset, setPreset] = useState('reading');

  const applyPreset = (id) => {
    setPreset(id);
    if (id === 'night') {
      setBrightness(5);
      setExtraDim(true);
      setDimIntensity(65);
    } else if (id === 'reading') {
      setBrightness(28);
      setExtraDim(true);
      setDimIntensity(22);
    } else if (id === 'normal') {
      setBrightness(55);
      setExtraDim(false);
      setDimIntensity(0);
    } else if (id === 'extra_bright') {
      setBrightness(100);
      setExtraDim(false);
      setDimIntensity(0);
    }
  };

  const overlayOpacity = extraDim ? Math.min(0.75, (dimIntensity / 100) * 0.85) : 0;

  return (
    <div className="phone-wrapper">
      <div>
        <div className="phone-frame" aria-label="Interactive app preview">
          <div className="phone-dim-overlay" style={{ opacity: overlayOpacity }} />
          <div className="phone-notch" />

          <div className="phone-row" style={{ marginBottom: 12 }}>
            <div>
              <div style={{ fontSize: 13, fontWeight: 700 }}>Brightness Controller</div>
              <div style={{ fontSize: 10, color: '#94a3b8' }}>Live UI preview</div>
            </div>
            <span className="tag sky" style={{ marginBottom: 0 }}>
              {preset.replace('_', ' ')}
            </span>
          </div>

          <div className="phone-card">
            <div className="phone-label">System Brightness</div>
            <div className="phone-value">{brightness}%</div>
            <input
              className="phone-slider"
              type="range"
              min="1"
              max="100"
              value={brightness}
              onChange={(e) => {
                setBrightness(Number(e.target.value));
                setPreset('manual');
              }}
            />
          </div>

          <div className="phone-card">
            <div className="phone-row" style={{ marginBottom: 8 }}>
              <div style={{ fontSize: 12, fontWeight: 700 }}>Extra Dim Overlay</div>
              <button
                type="button"
                className={`phone-toggle ${extraDim ? 'on' : ''}`}
                onClick={() => setExtraDim(!extraDim)}
              >
                {extraDim ? 'ON' : 'OFF'}
              </button>
            </div>
            <div className="phone-row" style={{ fontSize: 11, color: '#94a3b8', marginBottom: 4 }}>
              <span>Intensity</span>
              <strong style={{ color: '#8b5cf6' }}>{dimIntensity}%</strong>
            </div>
            <input
              className="phone-slider violet"
              type="range"
              min="0"
              max="95"
              value={dimIntensity}
              onChange={(e) => setDimIntensity(Number(e.target.value))}
            />
          </div>

          <div className="phone-presets">
            <button
              type="button"
              className={`phone-preset-btn ${preset === 'night' ? 'active' : ''}`}
              onClick={() => applyPreset('night')}
            >
              Night Mode
            </button>
            <button
              type="button"
              className={`phone-preset-btn ${preset === 'reading' ? 'active' : ''}`}
              onClick={() => applyPreset('reading')}
            >
              Reading Mode
            </button>
            <button
              type="button"
              className={`phone-preset-btn ${preset === 'normal' ? 'active' : ''}`}
              onClick={() => applyPreset('normal')}
            >
              Normal Mode
            </button>
            <button
              type="button"
              className={`phone-preset-btn ${preset === 'extra_bright' ? 'active' : ''}`}
              onClick={() => applyPreset('extra_bright')}
            >
              Extra Bright
            </button>
          </div>
        </div>
        <div className="phone-caption">Try dragging the sliders & tapping presets above</div>
      </div>
    </div>
  );
}

function HomePage({ navigate }) {
  return (
    <>
      <section className="hero-grid">
        <div>
          <div className="pill">Android Native App • Kotlin & Jetpack Compose</div>
          <h1 className="hero-title">
            Go <span className="gradient-text">Darker</span> Than Minimum.
            <br />
            Jump to Max in One Tap.
          </h1>
          <p className="hero-subtitle">
            Brightness Controller combines real Android system brightness control with a smooth,
            touch-through Extra Dim overlay (0–95%) so late-night reading stays comfortable without
            blocking taps.
          </p>
          <div className="cta-row">
            <button type="button" className="btn-primary" onClick={() => navigate('download')}>
              Download Android APK
            </button>
            <button type="button" className="btn-secondary" onClick={() => navigate('features')}>
              Explore Features
            </button>
          </div>
          <div className="stats-row">
            <div className="stat-item">
              <strong>0–95%</strong>
              <span>Safe Extra Dim Cap</span>
            </div>
            <div className="stat-item">
              <strong>4 Presets</strong>
              <span>Night, Reading, Normal, Max</span>
            </div>
            <div className="stat-item">
              <strong>0 Tracking</strong>
              <span>No Internet Permission</span>
            </div>
          </div>
        </div>

        <InteractivePhoneMockup />
      </section>

      <section style={{ marginTop: 64 }}>
        <div className="grid-3">
          <div className="card">
            <div className="icon-badge">🌙</div>
            <h3>True Touch-Through Dimming</h3>
            <p>
              Built with WindowManager overlay flags so taps, swipes, and gestures pass cleanly to
              the apps underneath while the dark filter stays steady.
            </p>
          </div>
          <div className="card">
            <div className="icon-badge sky">⚡</div>
            <h3>One-Tap Extra Bright</h3>
            <p>
              Disables the dim overlay and pushes Android brightness straight to the maximum
              permitted hardware value (255 / 100%).
            </p>
          </div>
          <div className="card">
            <div className="icon-badge">🛡️</div>
            <h3>Privacy-First Architecture</h3>
            <p>
              Zero ads, zero analytics, and no internet permission. Preferences are saved locally
              on your phone with clear permission explanations.
            </p>
          </div>
        </div>
      </section>
    </>
  );
}

function FeaturesPage() {
  const features = [
    {
      tag: 'HIGHEST PRIORITY',
      title: 'Extra Dim Overlay (0–95%)',
      desc: 'Draws a translucent black layer above apps using WindowManager. Capped at 95% opacity so your screen never becomes completely unreadable.'
    },
    {
      tag: 'MAXIMUM CLARITY',
      title: 'Extra Bright Mode',
      desc: 'Turns off any active dimming filter and sets system brightness to the highest value permitted by Android (255 / 100%), clearly noting hardware caps.'
    },
    {
      tag: 'REAL-TIME CONTROL',
      title: 'Manual Brightness Slider',
      desc: 'Direct, smooth adjustment of Settings.System.SCREEN_BRIGHTNESS with live percentage readout and raw 1–255 hardware indicator.'
    },
    {
      tag: 'ONE-TAP PROFILES',
      title: 'Quick Presets',
      desc: 'Instant switching between Night Mode (5% + 65% dim), Reading Mode (28% + 22% dim), Normal Mode (55% clear), and Extra Bright (100% clear).'
    },
    {
      tag: 'RELIABILITY',
      title: 'Foreground Service & Recovery',
      desc: 'DimOverlayService keeps the filter stable in the background, includes a persistent Turn OFF notification action, and restores state on reopen.'
    },
    {
      tag: 'TRANSPARENCY',
      title: 'Permission Guidance',
      desc: 'Explains why WRITE_SETTINGS and SYSTEM_ALERT_WINDOW are needed before redirecting to Android Settings—never silently bypassing controls.'
    }
  ];

  return (
    <section>
      <div className="section-header">
        <h2 className="section-title">Designed for Real Daily Comfort</h2>
        <p className="section-subtitle">
          Every feature in Brightness Controller uses documented, official Android APIs for broad
          compatibility across manufacturers.
        </p>
      </div>
      <div className="grid-3">
        {features.map((item) => (
          <div className="card" key={item.title}>
            <span className="tag sky">{item.tag}</span>
            <h3>{item.title}</h3>
            <p>{item.desc}</p>
          </div>
        ))}
      </div>
    </section>
  );
}

function HowItWorksPage() {
  const steps = [
    {
      num: '1',
      title: 'Grant System Brightness Permission',
      desc: 'Brightness Controller requests WRITE_SETTINGS with a clear explanation dialog so it can read and update Android’s real screen brightness slider.'
    },
    {
      num: '2',
      title: 'Enable Extra Dim Overlay Permission',
      desc: 'When you switch Extra Dim ON, Android asks for SYSTEM_ALERT_WINDOW. This lets the app display a non-interactive translucent black filter above other apps.'
    },
    {
      num: '3',
      title: 'WindowManager Touch-Through Layer',
      desc: 'DimOverlayService attaches a View with FLAG_NOT_FOCUSABLE and FLAG_NOT_TOUCHABLE flags so normal phone touches pass directly underneath without delay.'
    },
    {
      num: '4',
      title: 'Quick Turn OFF & State Restoration',
      desc: 'Turn the overlay off instantly from the app dashboard, the Reset button, or the persistent notification action. Your preferences persist safely in local storage.'
    }
  ];

  return (
    <section>
      <div className="section-header">
        <h2 className="section-title">How It Works Under the Hood</h2>
        <p className="section-subtitle">
          Clean separation of responsibilities built with Kotlin, Jetpack Compose, and Android
          lifecycle-aware components.
        </p>
      </div>
      <div className="grid-2">
        {steps.map((s) => (
          <div className="card step-card" key={s.num}>
            <div className="step-num">{s.num}</div>
            <div>
              <h3>{s.title}</h3>
              <p>{s.desc}</p>
            </div>
          </div>
        ))}
      </div>
      <div className="notice info">
        <strong>About Android’s native Extra Dim:</strong> Android 12+ includes a built-in Extra Dim
        setting that third-party apps cannot toggle via public APIs. Our app runs an independent,
        legitimate overlay filter and offers a shortcut to the native screen when your device
        provides it.
      </div>
    </section>
  );
}

function DownloadPage() {
  const [apkStatus, setApkStatus] = useState('checking');

  useEffect(() => {
    fetch(APK_DOWNLOAD_URL, { method: 'HEAD' })
      .then((res) => {
        if (res.ok) {
          setApkStatus('ready');
        } else {
          setApkStatus('missing');
        }
      })
      .catch(() => setApkStatus('missing'));
  }, []);

  return (
    <section>
      <div className="section-header">
        <h2 className="section-title">Download Brightness Controller</h2>
        <p className="section-subtitle">
          Install the native Android APK directly on Android 7.0 (API 24) and newer devices.
        </p>
      </div>

      <div className="grid-2">
        <div className="card">
          <span className="tag">ANDROID APK</span>
          <h3>Brightness Controller v1.0.0</h3>
          <p>
            Native Kotlin + Jetpack Compose build with Extra Dim overlay, Extra Bright mode, quick
            presets, and full dark Material 3 dashboard.
          </p>

          <ul className="meta-list">
            <li>
              <span>Package</span>
              <strong>com.brightnesscontroller.app</strong>
            </li>
            <li>
              <span>Min Android</span>
              <strong>Android 7.0 (API 24)</strong>
            </li>
            <li>
              <span>Build Variant</span>
              <strong>Debug APK (app-debug.apk)</strong>
            </li>
          </ul>

          <div style={{ marginTop: 20 }}>
            {apkStatus === 'ready' ? (
              <a href={APK_DOWNLOAD_URL} download className="btn-primary" style={{ width: '100%' }}>
                Download app-debug.apk
              </a>
            ) : (
              <div className="notice" style={{ marginTop: 0 }}>
                {apkStatus === 'checking'
                  ? 'Checking APK availability…'
                  : 'No APK file is currently hosted at /downloads/app-debug.apk. Build the Android app and copy app/build/outputs/apk/debug/app-debug.apk into website/public/downloads/ before deploying.'}
              </div>
            )}
          </div>
        </div>

        <div className="card">
          <span className="tag sky">INSTALLATION GUIDE</span>
          <h3>How to Install on Android</h3>
          <ul className="meta-list">
            <li>
              <span>Step 1</span>
              <strong>Download the APK file</strong>
            </li>
            <li>
              <span>Step 2</span>
              <strong>Tap the file in Downloads</strong>
            </li>
            <li>
              <span>Step 3</span>
              <strong>Allow “Install unknown apps” if prompted</strong>
            </li>
            <li>
              <span>Step 4</span>
              <strong>Open app & grant permissions</strong>
            </li>
          </ul>
          <p style={{ marginTop: 14 }}>
            You can revoke “Install unknown apps” right after installation finishes.
          </p>
        </div>
      </div>
    </section>
  );
}

function PermissionsPage() {
  const perms = [
    {
      name: 'WRITE_SETTINGS',
      title: 'Modify System Settings',
      desc: 'Required by Android to read and write Settings.System.SCREEN_BRIGHTNESS for real display brightness control and Extra Bright.'
    },
    {
      name: 'SYSTEM_ALERT_WINDOW',
      title: 'Display Over Other Apps',
      desc: 'Required to draw the touch-through translucent black Extra Dim overlay above apps so brightness can go below the hardware minimum.'
    },
    {
      name: 'FOREGROUND_SERVICE_SPECIAL_USE',
      title: 'Foreground Service',
      desc: 'Keeps the Extra Dim overlay active reliably while you switch apps and avoids unexpected system termination.'
    },
    {
      name: 'POST_NOTIFICATIONS',
      title: 'Notifications (Android 13+)',
      desc: 'Shows a quiet ongoing notification with a one-tap Turn OFF button whenever Extra Dim is running.'
    }
  ];

  return (
    <section>
      <div className="section-header">
        <h2 className="section-title">Permissions & Privacy</h2>
        <p className="section-subtitle">
          Brightness Controller does not request INTERNET, camera, microphone, contacts, or storage
          permissions.
        </p>
      </div>
      <div className="grid-2">
        {perms.map((p) => (
          <div className="card" key={p.name}>
            <span className="tag">{p.name}</span>
            <h3>{p.title}</h3>
            <p>{p.desc}</p>
          </div>
        ))}
      </div>
      <div className="notice">
        <strong>Privacy Guarantee:</strong> All user settings (last dim intensity, preset choice,
        and auto-restore preference) stay strictly inside your phone’s local SharedPreferences. The
        overlay View is non-clickable and cannot record screen taps or keystrokes.
      </div>
    </section>
  );
}

function AboutPage() {
  return (
    <section>
      <div className="section-header">
        <h2 className="section-title">About Brightness Controller</h2>
        <p className="section-subtitle">
          Built as a complete full-stack mobile + web project focused on clean architecture, honest
          platform limits, and modern dark UI design.
        </p>
      </div>
      <div className="grid-2">
        <div className="card">
          <span className="tag sky">TECH STACK</span>
          <h3>Android & Web Engineering</h3>
          <ul className="meta-list">
            <li>
              <span>Mobile App</span>
              <strong>Kotlin + Jetpack Compose</strong>
            </li>
            <li>
              <span>Design System</span>
              <strong>Material 3 Dark (#080B14)</strong>
            </li>
            <li>
              <span>Website</span>
              <strong>React + Vite</strong>
            </li>
            <li>
              <span>Hosting</span>
              <strong>Firebase Hosting Ready</strong>
            </li>
          </ul>
        </div>
        <div className="card">
          <span className="tag">LIMITATIONS</span>
          <h3>Honest Hardware Boundaries</h3>
          <p>
            Standard Android apps can set brightness up to 100% of the permitted system range (value
            255). High Brightness Mode (HBM) sunlight boost is strictly controlled by each phone
            manufacturer’s firmware and ambient light sensor.
          </p>
          <p style={{ marginTop: 12 }}>
            Our Extra Dim feature uses an independent, touch-through overlay capped at 95% opacity
            rather than claiming access to Android’s restricted internal Extra Dim toggle.
          </p>
        </div>
      </div>
    </section>
  );
}

export default function App() {
  const [page, setPage] = useState('home');
  const [menuOpen, setMenuOpen] = useState(false);

  const navigate = (nextPage) => {
    setPage(nextPage);
    setMenuOpen(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  return (
    <div className="app-shell">
      <header className="navbar">
        <div className="container nav-inner">
          <button type="button" className="brand" onClick={() => navigate('home')}>
            <span className="brand-icon">☀</span>
            <span>Brightness Controller</span>
          </button>

          <button
            type="button"
            className="mobile-menu-btn"
            onClick={() => setMenuOpen((prev) => !prev)}
            aria-label="Toggle navigation"
          >
            {menuOpen ? 'Close' : 'Menu'}
          </button>

          <nav className={`nav-links ${menuOpen ? 'open' : ''}`} aria-label="Main navigation">
            {NAV_ITEMS.map((item) => (
              <button
                key={item.id}
                type="button"
                className={`nav-btn ${page === item.id ? 'active' : ''}`}
                onClick={() => navigate(item.id)}
              >
                {item.label}
              </button>
            ))}
          </nav>
        </div>
      </header>

      <main className="main-content">
        <div className="container">
          {page === 'home' && <HomePage navigate={navigate} />}
          {page === 'features' && <FeaturesPage />}
          {page === 'how-it-works' && <HowItWorksPage />}
          {page === 'download' && <DownloadPage />}
          {page === 'permissions' && <PermissionsPage />}
          {page === 'about' && <AboutPage />}
        </div>
      </main>

      <footer className="footer">
        <div className="container footer-inner">
          <div>© {new Date().getFullYear()} Brightness Controller • Official Android APIs</div>
          <div className="footer-links">
            <button type="button" onClick={() => navigate('features')}>
              Features
            </button>
            <button type="button" onClick={() => navigate('download')}>
              Download
            </button>
            <button type="button" onClick={() => navigate('permissions')}>
              Privacy
            </button>
            <button type="button" onClick={() => navigate('about')}>
              About
            </button>
          </div>
        </div>
      </footer>
    </div>
  );
}
