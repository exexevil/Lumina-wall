(() => {
  'use strict';

  const GITHUB_RELEASES_API = 'https://api.github.com/repos/exexevil/Lumina-wall/releases/latest';

  // 1. Mobile Navigation Drawer
  const menuToggle = document.getElementById('menu-toggle');
  const mobileNav = document.getElementById('mobile-nav');

  function setMenuOpen(open) {
    if (!menuToggle || !mobileNav) return;
    menuToggle.setAttribute('aria-expanded', String(open));
    mobileNav.hidden = !open;
  }

  if (menuToggle && mobileNav) {
    menuToggle.addEventListener('click', () => {
      const isOpen = menuToggle.getAttribute('aria-expanded') === 'true';
      setMenuOpen(!isOpen);
    });

    mobileNav.querySelectorAll('a').forEach((link) => {
      link.addEventListener('click', () => setMenuOpen(false));
    });

    document.addEventListener('keydown', (event) => {
      if (event.key === 'Escape' && menuToggle.getAttribute('aria-expanded') === 'true') {
        setMenuOpen(false);
        menuToggle.focus();
      }
    });
  }

  // 2. Scroll Reveal Animations (Respecting prefers-reduced-motion)
  const revealNodes = document.querySelectorAll('.reveal');
  const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  if (prefersReducedMotion || !('IntersectionObserver' in window)) {
    revealNodes.forEach((node) => node.classList.add('is-visible'));
  } else {
    const observer = new IntersectionObserver(
      (entries, obs) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            obs.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12, rootMargin: '0px 0px -36px 0px' }
    );
    revealNodes.forEach((node) => observer.observe(node));
  }

  // 3. Hero Phone Mockup Switcher
  const heroPhoneImg = document.getElementById('hero-phone-img');
  const screenButtons = document.querySelectorAll('.hero-screen-switcher .switch-pill');

  screenButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const nextSrc = btn.dataset.screen;
      const nextAlt = btn.dataset.alt;
      if (!heroPhoneImg || !nextSrc) return;

      screenButtons.forEach((b) => {
        const active = b === btn;
        b.classList.toggle('is-active', active);
        b.setAttribute('aria-selected', String(active));
      });

      heroPhoneImg.style.opacity = '0.65';
      heroPhoneImg.src = nextSrc;
      if (nextAlt) heroPhoneImg.alt = nextAlt;
      requestAnimationFrame(() => {
        heroPhoneImg.style.opacity = '1';
      });
    });
  });

  // 4. Interactive Blur Studio Preview
  const blurImg = document.getElementById('blur-demo-img');
  const blurSlider = document.getElementById('blur-slider');
  const blurValueEl = document.getElementById('blur-percent-value');
  const blurReadout = document.getElementById('blur-readout');
  const compareBtn = document.getElementById('compare-original-btn');
  const resetBtn = document.getElementById('blur-reset-btn');
  const presetBtns = document.querySelectorAll('.preset-row .preset-chip');
  const targetBtns = document.querySelectorAll('.target-row .target-pill');
  const targetStatus = document.getElementById('blur-target-status');

  let currentBlur = 22;
  let isComparingOriginal = false;

  function renderBlurState() {
    const displayed = isComparingOriginal ? 0 : currentBlur;
    const radiusPx = ((displayed / 100) * 28).toFixed(1);

    if (blurImg) {
      blurImg.style.filter = `blur(${radiusPx}px)`;
    }
    if (blurSlider) {
      blurSlider.value = String(currentBlur);
    }
    if (blurValueEl) {
      blurValueEl.textContent = `${currentBlur}%`;
    }
    if (blurReadout) {
      blurReadout.textContent = isComparingOriginal ? 'Original 0%' : `Blur ${currentBlur}%`;
    }

    presetBtns.forEach((btn) => {
      const val = Number(btn.dataset.blur);
      btn.classList.toggle('is-active', val === currentBlur);
    });
  }

  if (blurSlider) {
    blurSlider.addEventListener('input', (event) => {
      currentBlur = Number(event.target.value);
      renderBlurState();
    });
  }

  presetBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      currentBlur = Number(btn.dataset.blur || 0);
      renderBlurState();
    });
  });

  if (resetBtn) {
    resetBtn.addEventListener('click', () => {
      currentBlur = 0;
      renderBlurState();
    });
  }

  if (compareBtn) {
    const startCompare = () => {
      isComparingOriginal = true;
      compareBtn.classList.add('is-comparing');
      renderBlurState();
    };
    const endCompare = () => {
      if (!isComparingOriginal) return;
      isComparingOriginal = false;
      compareBtn.classList.remove('is-comparing');
      renderBlurState();
    };

    compareBtn.addEventListener('pointerdown', startCompare);
    compareBtn.addEventListener('pointerup', endCompare);
    compareBtn.addEventListener('pointerleave', endCompare);
    compareBtn.addEventListener('pointercancel', endCompare);
    compareBtn.addEventListener('keydown', (e) => {
      if (e.key === ' ' || e.key === 'Enter') {
        e.preventDefault();
        startCompare();
      }
    });
    compareBtn.addEventListener('keyup', (e) => {
      if (e.key === ' ' || e.key === 'Enter') endCompare();
    });
  }

  targetBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      targetBtns.forEach((b) => b.classList.toggle('is-active', b === btn));
      if (targetStatus && btn.dataset.target) {
        targetStatus.textContent = `Target: ${btn.dataset.target}`;
      }
    });
  });

  renderBlurState();

  // 5. Interactive Theme & Favorites Preview
  const themeStage = document.getElementById('theme-preview-stage');
  const themeLabel = document.getElementById('active-theme-label');
  const themeButtons = document.querySelectorAll('.theme-switcher .preset-chip');
  const heartButtons = document.querySelectorAll('.heart-toggle');
  const favCounter = document.getElementById('favorite-counter');

  themeButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const mode = btn.dataset.previewTheme || 'dark';
      themeButtons.forEach((b) => b.classList.toggle('is-active', b === btn));
      if (themeStage) {
        themeStage.classList.remove('is-dark', 'is-light', 'is-system');
        themeStage.classList.add(`is-${mode}`);
      }
      if (themeLabel) {
        themeLabel.textContent =
          mode === 'light' ? 'Frosted Light' : mode === 'system' ? 'System Auto' : 'Dark Mode';
      }
    });
  });

  function updateFavoriteCount() {
    if (!favCounter) return;
    const saved = document.querySelectorAll('.heart-toggle.is-saved').length;
    favCounter.textContent =
      saved === 1 ? '1 wallpaper pinned' : `${saved} wallpapers pinned`;
  }

  heartButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const saved = btn.classList.toggle('is-saved');
      btn.setAttribute('aria-pressed', String(saved));
      const svg = btn.querySelector('svg');
      if (svg) svg.setAttribute('fill', saved ? 'currentColor' : 'none');
      updateFavoriteCount();
    });
  });

  // 6. Accessible Screenshot Lightbox
  const lightbox = document.getElementById('screenshot-lightbox');
  const lightboxImg = document.getElementById('lightbox-img');
  const lightboxCaption = document.getElementById('lightbox-caption');
  const lightboxClose = document.getElementById('lightbox-close');
  const lightboxBackdrop = document.getElementById('lightbox-backdrop');
  let lastTriggerEl = null;

  function openLightbox(trigger, src, caption) {
    if (!lightbox || !lightboxImg || !lightboxCaption) return;
    lastTriggerEl = trigger;
    lightboxImg.src = src;
    lightboxImg.alt = caption;
    lightboxCaption.textContent = caption;
    lightbox.hidden = false;
    lightboxClose?.focus();
  }

  function closeLightbox() {
    if (!lightbox) return;
    lightbox.hidden = true;
    if (lastTriggerEl) {
      lastTriggerEl.focus();
      lastTriggerEl = null;
    }
  }

  document.querySelectorAll('.js-lightbox-trigger').forEach((btn) => {
    btn.addEventListener('click', () => {
      openLightbox(btn, btn.dataset.src || '', btn.dataset.caption || '');
    });
  });

  lightboxClose?.addEventListener('click', closeLightbox);
  lightboxBackdrop?.addEventListener('click', closeLightbox);
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && lightbox && !lightbox.hidden) {
      closeLightbox();
    }
  });

  // 7. Live GitHub Releases Sync (Keeps Download Button Tied to Latest Verified .apk Asset)
  async function syncLatestApkRelease() {
    try {
      const response = await fetch(GITHUB_RELEASES_API, {
        headers: { Accept: 'application/vnd.github+json' },
      });
      if (!response.ok) return;

      const release = await response.json();
      if (!release || !Array.isArray(release.assets)) return;

      const apkAsset = release.assets.find(
        (asset) =>
          typeof asset.name === 'string' &&
          asset.name.toLowerCase().endsWith('.apk') &&
          typeof asset.browser_download_url === 'string'
      );
      if (!apkAsset) return;

      document.querySelectorAll('.js-apk-download').forEach((anchor) => {
        anchor.href = apkAsset.browser_download_url;
      });

      const downloadLabel = document.getElementById('main-download-label');
      const versionTag = document.getElementById('download-version-tag');
      const releasePageLink = document.getElementById('release-page-link');
      const footerReleaseLink = document.getElementById('footer-release-link');
      const apkSizeValue = document.getElementById('apk-size-value');
      const heroPill = document.getElementById('hero-version-pill');

      if (downloadLabel) downloadLabel.textContent = `Download ${apkAsset.name}`;
      if (versionTag && release.tag_name) {
        versionTag.textContent = `Tag: ${release.tag_name}`;
      }
      if (releasePageLink && release.html_url) {
        releasePageLink.href = release.html_url;
      }
      if (footerReleaseLink && release.html_url) {
        footerReleaseLink.href = release.html_url;
      }
      if (apkSizeValue && typeof apkAsset.size === 'number' && apkAsset.size > 0) {
        const mb = (apkAsset.size / (1024 * 1024)).toFixed(1);
        apkSizeValue.textContent = `${mb} MB`;
      }
      if (heroPill && release.tag_name) {
        heroPill.textContent = `Latest Verified Release: ${release.tag_name} (${apkAsset.name})`;
      }
    } catch {
      // Offline or rate-limited: preserve the verified fallback link in HTML
    }
  }

  syncLatestApkRelease();
})();
