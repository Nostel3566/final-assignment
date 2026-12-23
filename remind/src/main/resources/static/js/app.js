(function () {
	const overlay = document.getElementById('alert-overlay');
	if (!overlay) return;

	const PREFS_KEY = 'remind.prefs';
	const FLASH_LIMIT_MS = 60000;
	const BEEP_COUNT = 3;
	const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
	const toast = document.getElementById('toast');
	const flashBox = document.getElementById('pref-flash');
	const soundBox = document.getElementById('pref-sound');
	let hideTimer = null;
	let toastTimer = null;
	let currentId = null;

	function readPrefs() {
		try {
			return JSON.parse(localStorage.getItem(PREFS_KEY) || '{}');
		} catch (e) {
			return {};
		}
	}

	function meta(name) {
		const el = document.querySelector(`meta[name="${name}"]`);
		return el ? el.content : null;
	}

	if (flashBox) {
		flashBox.checked = readPrefs().flash !== false;
		flashBox.addEventListener('change', savePrefs);
	}
	if (soundBox) {
		soundBox.checked = readPrefs().sound === true;
		soundBox.addEventListener('change', savePrefs);
	}

	function savePrefs() {
		localStorage.setItem(PREFS_KEY, JSON.stringify({
			flash: flashBox ? flashBox.checked : true,
			sound: soundBox ? soundBox.checked : false
		}));
	}

	function formatTime(value) {
		const date = new Date(value);
		if (Number.isNaN(date.getTime())) return '';
		return date.toLocaleString('ko-KR', { month: 'numeric', day: 'numeric', hour: '2-digit', minute: '2-digit' });
	}

	function showToast(message) {
		toast.textContent = message;
		toast.hidden = false;
		clearTimeout(toastTimer);
		toastTimer = setTimeout(() => { toast.hidden = true; }, 5000);
	}

	function playBeeps() {
		try {
			const ctx = new (window.AudioContext || window.webkitAudioContext)();
			for (let i = 0; i < BEEP_COUNT; i++) {
				const osc = ctx.createOscillator();
				const gain = ctx.createGain();
				osc.frequency.value = 880;
				gain.gain.value = 0.15;
				osc.connect(gain).connect(ctx.destination);
				osc.start(ctx.currentTime + i * 0.6);
				osc.stop(ctx.currentTime + i * 0.6 + 0.3);
			}
		} catch (e) {
			// 소리를 재생할 수 없는 기기에서는 화면 알림만 보여 준다.
		}
	}

	function close() {
		overlay.hidden = true;
		overlay.classList.remove('is-flashing');
		clearTimeout(hideTimer);
		currentId = null;
	}

	function show(alert) {
		if (!alert.fullScreen) {
			showToast(`${alert.title} 시간이 되었어요 (${formatTime(alert.remindAt)})`);
			return;
		}
		currentId = alert.memoryId;
		overlay.querySelector('#alert-title').textContent = alert.title;
		overlay.querySelector('#alert-body').textContent =
			`예약 시간이 되었습니다. (${formatTime(alert.remindAt)})`;
		overlay.querySelector('#alert-open').setAttribute('href', `/memories/${alert.memoryId}`);
		overlay.hidden = false;

		const prefs = readPrefs();
		overlay.classList.toggle('is-flashing', prefs.flash !== false && !reduceMotion.matches);
		if (prefs.sound === true) playBeeps();

		clearTimeout(hideTimer);
		hideTimer = setTimeout(close, FLASH_LIMIT_MS);
		overlay.querySelector('[data-alert-action="close"]').focus();
	}

	async function snooze() {
		const id = currentId;
		if (!id) return close();
		const headers = {};
		if (meta('_csrf_header')) headers[meta('_csrf_header')] = meta('_csrf');
		const response = await fetch(`/api/memories/${id}/snooze`, { method: 'PATCH', headers: headers });
		close();
		showToast(response.ok ? '10분 뒤에 다시 알려 드릴게요.' : '미루지 못했어요. 다시 시도해 주세요.');
	}

	overlay.addEventListener('click', (event) => {
		const action = event.target.closest('[data-alert-action]');
		if (!action) return;
		if (action.dataset.alertAction === 'snooze') snooze();
		if (action.dataset.alertAction === 'close') close();
	});

	document.addEventListener('keydown', (event) => {
		if (event.key === 'Escape' && !overlay.hidden) close();
	});

	function connect() {
		if (!window.StompJs) return;
		const client = new window.StompJs.Client({
			brokerURL: `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/ws`,
			reconnectDelay: 10000,
			onConnect: () => {
				client.subscribe('/user/queue/alerts', (message) => show(JSON.parse(message.body)));
			}
		});
		client.activate();
	}

	connect();
})();
