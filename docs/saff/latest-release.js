(() => {
  const apkLink = document.getElementById('apk-link');
  const releaseLink = document.getElementById('release-link');
  const status = document.getElementById('release-status');

  async function updateReleaseLinks() {
    let url = 'https://api.github.com/repos/VDHSN/fallen-apps/releases?per_page=100';
    let latest = null;

    while (url && !latest) {
      const response = await fetch(url, { headers: { Accept: 'application/vnd.github+json' } });
      if (!response.ok) throw new Error('Could not load releases');
      const releases = await response.json();

      for (const release of releases) {
        const match = /^saff-v(\d+\.\d+\.\d+)$/.exec(release.tag_name);
        if (release.draft || !match) continue;
        const asset = release.assets.find((item) =>
          item.name === `saff-${match[1]}.apk` && item.state === 'uploaded'
        );
        if (asset) {
          latest = { release, asset };
          break;
        }
      }

      const next = response.headers.get('Link')?.match(/<([^>]+)>;\s*rel="next"/);
      url = next ? next[1] : null;
    }

    if (!latest) throw new Error('No release with an APK');
    apkLink.href = latest.asset.browser_download_url;
    apkLink.textContent = 'Download APK';
    releaseLink.href = latest.release.html_url;
    releaseLink.textContent = 'Release notes';
    status.textContent = `${latest.release.tag_name}${latest.release.prerelease ? ' (prerelease)' : ''}`;
  }

  status.textContent = 'Looking up the latest trunk release…';
  updateReleaseLinks().catch(() => {
    status.textContent = 'Could not load the latest release. Browse releases on GitHub instead.';
  });
})();
