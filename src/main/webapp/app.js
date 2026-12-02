/* =========================================================
   知序 · AI 学习工作室 — 前端交互
   无框架、无构建步骤，作为静态资源由 Tomcat 9 默认 Servlet 提供。
   ========================================================= */

const ICONS = {
    chat: '<path d="M21 14.5a4.5 4.5 0 0 1-4.5 4.5H8l-5 3V7.5A4.5 4.5 0 0 1 7.5 3h9A4.5 4.5 0 0 1 21 7.5z"/><path d="M8 8h8M8 12h5"/>',
    map: '<path d="m3 6 6-3 6 3 6-3v15l-6 3-6-3-6 3z"/><path d="M9 3v15M15 6v15"/>',
    target: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="5"/><circle cx="12" cy="12" r="1.2"/>',
    chart: '<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>',
    compass: '<circle cx="12" cy="12" r="9"/><path d="m15.5 8.5-2 5-5 2 2-5z"/>',
    layers: '<path d="m12 3 9 5-9 5-9-5z"/><path d="m3 12 9 5 9-5"/><path d="m3 16 9 5 9-5"/>',
    spark: '<path d="M12 2.5c.6 5.2 3.8 8.4 9 9-5.2.6-8.4 3.8-9 9-.6-5.2-3.8-8.4-9-9 5.2-.6 8.4-3.8 9-9z"/>',
    send: '<path d="M21 3 10 14"/><path d="m21 3-7 18-4-7-7-4z"/>',
    menu: '<path d="M4 7h16M4 12h16M4 17h16"/>',
    refresh: '<path d="M20 11a8 8 0 1 0-2.3 5.7"/><path d="M20 4v7h-7"/>',
    check: '<path d="m5 12 4 4L19 6"/>',
    x: '<path d="m6 6 12 12M18 6 6 18"/>',
    copy: '<rect x="8" y="8" width="11" height="12" rx="2"/><path d="M16 8V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h2"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3.5 2"/>',
    flame: '<path d="M12 22c4.4 0 7-2.8 7-6.6 0-3.1-2-5.4-3.5-7.2-.8-1-1.5-2.1-1.5-3.7-2.7 1.2-4 4-4 6.3 0 1.5.5 2.5 1.2 3.4-1.4.2-2.5 1.5-2.5 3 0 2 1.5 3.6 3.6 3.6 1.8 0 3.2-1.2 3.2-2.9 0-1.6-.9-2.6-1.8-3.8 2.2 1 3.8 3 3.8 5.3 0 2.3-2.1 4.3-5.5 4.3z"/>',
    brain: '<path d="M9.5 4A3.5 3.5 0 0 0 6 7.5v.2A3.5 3.5 0 0 0 4 11c0 1 .4 1.9 1.1 2.5A3 3 0 0 0 6 19a3 3 0 0 0 3.5 2V4z"/><path d="M14.5 4A3.5 3.5 0 0 1 18 7.5v.2a3.5 3.5 0 0 1 2 3.3c0 1-.4 1.9-1.1 2.5A3 3 0 0 1 18 19a3 3 0 0 1-3.5 2V4z"/>',
    arrowRight: '<path d="M5 12h14M13 6l6 6-6 6"/>',
    arrowUpRight: '<path d="M7 17 17 7M7 7h10v10"/>',
    chevronRight: '<path d="m9 18 6-6-6-6"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M8 3v4M16 3v4M3 10h18"/>',
    alert: '<path d="M12 3 2 21h20z"/><path d="M12 9v5M12 17.5v.5"/>',
    trophy: '<path d="M8 4h8v5a4 4 0 0 1-8 0z"/><path d="M8 6H4v2a4 4 0 0 0 4 4M16 6h4v2a4 4 0 0 1-4 4M12 13v4M8 21h8"/><path d="M9 17h6v4H9z"/>',
    rotate: '<path d="M3 11a9 9 0 1 1 2.6 6.4"/><path d="M3 4v7h7"/>',
    lightbulb: '<path d="M9 18h6M10 21h4"/><path d="M8.5 14.5A6 6 0 1 1 15.5 14.5c-.9.7-1.5 1.5-1.5 2.5h-4c0-1-.6-1.8-1.5-2.5z"/>',
    play: '<path d="m8 5 11 7-11 7z"/>',
    book: '<path d="M4 5a3 3 0 0 1 3-2h13v18H7a3 3 0 0 1-3-3z"/><path d="M4 5v13M8 7h8M8 11h6"/>',
    user: '<circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/>',
    grid: '<rect x="4" y="4" width="7" height="7" rx="1"/><rect x="13" y="4" width="7" height="7" rx="1"/><rect x="4" y="13" width="7" height="7" rx="1"/><rect x="13" y="13" width="7" height="7" rx="1"/>',
    help: '<circle cx="12" cy="12" r="9"/><path d="M9.4 9a2.7 2.7 0 1 1 3.8 2.6c-.8.4-1.2 1.1-1.2 2v.4"/><path d="M12 17v.2"/>',
};

function icon(name) {
    const key = String(name).replace(/-([a-z])/g, (_, letter) => letter.toUpperCase());
    const body = ICONS[key] || ICONS.spark;
    return `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${body}</svg>`;
}

const MODES = {
    tutor: {
        label: '启发导师',
        note: '启发导师 · 先定位卡点',
        placeholder: '描述你卡住的地方，越具体越好…',
    },
    explain: {
        label: '概念拆解',
        note: '概念拆解 · 费曼式解释',
        placeholder: '想弄懂哪个概念？也可以贴一段材料…',
    },
    plan: {
        label: '学习规划',
        note: '学习规划 · 拆成周节奏',
        placeholder: '说说你的目标、基础和每周可投入的时间…',
    },
    quiz: {
        label: '测验教练',
        note: '测验教练 · 用问题诊断',
        placeholder: '想测哪个主题？我会先出几道诊断题…',
    },
};

const VIEW_META = {
    chat: { title: '对话', crumb: '对话' },
    plan: { title: '学习计划', crumb: '学习计划' },
    quiz: { title: '测验', crumb: '测验' },
    progress: { title: '学习进度', crumb: '学习进度' },
    guide: { title: '使用手册', crumb: '使用手册' },
};

const state = {
    view: 'chat',
    mode: 'tutor',
    ai: null,
    activeSessionId: null,
    sessions: [],
    plans: [],
    plan: null,
    planCount: 0,
    stats: null,
    weekly: [],
    topics: [],
    activity: [],
    quiz: null,
    quizAnswers: [],
    quizIndex: 0,
    quizResult: null,
    quizConfig: { topic: '', difficulty: 'medium', count: 5 },
    sending: false,
    bootstrapped: false,
};

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

let toastTimer = null;
let lastFocus = null;

document.addEventListener('DOMContentLoaded', init);

async function init() {
    hydrateIcons();
    setDateLabels();
    bindStaticEvents();
    switchView(location.hash.replace('#', '') || 'chat', false);
    await loadBootstrap(true);
    $('#message-input').focus();
}

function hydrateIcons(root = document) {
    $$('[data-icon]', root).forEach((el) => {
        el.innerHTML = icon(el.dataset.icon);
    });
}

function setDateLabels() {
    const now = new Date();
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
    $('#date-chip').textContent = `${now.getMonth() + 1} 月 ${now.getDate()} 日 · ${weekdays[now.getDay()]}`;
    $('#context-date').textContent = `${String(now.getMonth() + 1).padStart(2, '0')}.${String(now.getDate()).padStart(2, '0')}`;
}

function bindStaticEvents() {
    $$('.nav-item').forEach((button) => {
        button.addEventListener('click', () => switchView(button.dataset.view));
    });

    $('#menu-button').addEventListener('click', () => document.body.classList.add('sidebar-open'));
    $('#sidebar-scrim').addEventListener('click', closeSidebar);
    $('#help-button').addEventListener('click', () => switchView('guide'));

    $('#new-chat-btn').addEventListener('click', newSession);
    $('#refresh-sessions').addEventListener('click', async () => {
        await loadBootstrap(false);
        toast('学习记录已刷新');
    });

    $$('.mode-btn').forEach((button) => {
        button.addEventListener('click', () => setMode(button.dataset.mode));
    });

    $$('[data-quick]').forEach((button) => {
        button.addEventListener('click', () => handleQuickAction(button));
    });

    document.addEventListener('click', (event) => {
        const copy = event.target.closest('[data-copy-target]');
        if (copy) {
            const target = document.getElementById(copy.dataset.copyTarget);
            copyText(target ? target.textContent : '');
            return;
        }
        const jump = event.target.closest('[data-jump]');
        if (jump) {
            switchView(jump.dataset.jump);
        }
    });

    $$('[data-guide-link]').forEach((link) => {
        link.addEventListener('click', (event) => {
            event.preventDefault();
            const target = document.getElementById(link.dataset.guideLink);
            if (!target) return;
            target.scrollIntoView({ behavior: 'smooth', block: 'start' });
            setActiveGuideLink(link.dataset.guideLink);
        });
    });

    const guideView = $('#view-guide');
    if (guideView) {
        guideView.addEventListener('scroll', () => {
            if (state.view === 'guide') updateGuideToc();
        }, { passive: true });
    }

    $('#composer').addEventListener('submit', (event) => {
        event.preventDefault();
        sendMessage($('#message-input').value);
    });

    const input = $('#message-input');
    input.addEventListener('input', autoGrow);
    input.addEventListener('keydown', (event) => {
        if (event.key === 'Enter' && !event.shiftKey) {
            event.preventDefault();
            $('#composer').requestSubmit();
        }
    });

    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape') {
            closeSidebar();
        }
        const target = event.target;
        const typing = target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement || target.isContentEditable;
        if (!typing && event.key.toLowerCase() === 'n') {
            event.preventDefault();
            newSession();
        }
    });

    $('#session-list').addEventListener('click', (event) => {
        const item = event.target.closest('.session-item');
        if (item) {
            loadSession(item.dataset.id);
        }
    });

    $('#message-list').addEventListener('click', (event) => {
        const copy = event.target.closest('.copy-button');
        if (copy) {
            copyText(copy.dataset.content || '');
            return;
        }
        const followup = event.target.closest('.followup-chip');
        if (followup) {
            sendMessage(followup.dataset.prompt || followup.textContent);
        }
    });

    $('#plan-form').addEventListener('submit', generatePlan);
    $('#plan-history').addEventListener('click', (event) => {
        const item = event.target.closest('.history-item');
        if (!item) return;
        const plan = state.plans.find((candidate) => candidate.id === item.dataset.id);
        if (plan) {
            state.plan = plan;
            renderPlan(plan);
            renderPlanHistory();
        }
    });
    $('#context-plan').addEventListener('click', (event) => {
        if (event.target.closest('[data-open-plan]')) {
            switchView('plan');
        }
    });

    $('#quiz-form').addEventListener('submit', (event) => {
        event.preventDefault();
        startQuiz();
    });
    $$('#quiz-difficulty button').forEach((button) => {
        button.addEventListener('click', () => {
            $$('#quiz-difficulty button').forEach((item) => item.classList.remove('active'));
            button.classList.add('active');
        });
    });
    $$('#quiz-count button').forEach((button) => {
        button.addEventListener('click', () => {
            $$('#quiz-count button').forEach((item) => item.classList.remove('active'));
            button.classList.add('active');
        });
    });
    $('#quiz-options').addEventListener('click', (event) => {
        const option = event.target.closest('.quiz-option');
        if (option) selectQuizOption(Number(option.dataset.index));
    });
    $('#quiz-back').addEventListener('click', previousQuizQuestion);
    $('#quiz-next').addEventListener('click', nextQuizQuestion);
    $('#quiz-result').addEventListener('click', handleQuizResultClick);
}

async function loadBootstrap(initial) {
    try {
        const data = await api('api/bootstrap');
        applyStudioData(data);
        state.bootstrapped = true;
        if (initial) {
            if (data.plans && data.plans.length) {
                state.plan = data.plans[0];
                renderPlan(state.plan, false);
            }
            renderPlanHistory();
        }
    } catch (error) {
        if (initial) {
            toast(error.message || '无法连接服务，请刷新页面重试', true);
        }
    }
}

function applyStudioData(data) {
    state.stats = data.stats || null;
    state.weekly = data.weekly || [];
    state.topics = data.topics || [];
    state.activity = data.activity || [];
    state.sessions = data.sessions || [];
    state.ai = data.ai || null;
    if (data.plans && data.plans.length) {
        state.plans = data.plans;
        if (!state.plan) {
            state.plan = data.plans[0];
        }
    }
    state.planCount = data.stats && Number.isFinite(data.stats.planCount)
        ? data.stats.planCount
        : state.plans.length;

    renderAiStatus(data.ai);
    renderSessions();
    renderContext();
    renderProgress();
    renderPlanHistory();
    updatePlanCount();
}

async function refreshStudio() {
    try {
        const data = await api('api/bootstrap');
        applyStudioData(data);
    } catch (error) {
        // 静默刷新失败不打断当前操作
    }
}

function renderAiStatus(ai) {
    if (!ai) return;
    const demo = ai.mode !== 'live';
    $('#ai-pill').classList.toggle('demo', demo);
    $('.ai-card').classList.toggle('demo', demo);
    $('#ai-pill-label').textContent = demo ? '本地演示' : 'AI 在线';
    $('#ai-label').textContent = ai.label || (demo ? '本地演示模式' : 'AI 已连接');
    $('#ai-badge').textContent = demo ? 'DEMO' : 'LIVE';
    $('#ai-detail').textContent = demo
        ? '无需密钥，完整功能可直接体验'
        : `${ai.model || '模型'} · ${ai.provider || 'openai-compatible'}`;
    $('#ai-label').title = demo
        ? '配置 AI_API_KEY 后自动切换到真实模型'
        : (ai.model || '');

    const guideMode = $('#guide-ai-mode');
    if (guideMode) {
        guideMode.textContent = demo ? '本地演示' : 'AI 在线';
        $('#guide-ai-detail').textContent = demo
            ? '无需密钥，完整流程可体验'
            : `${ai.model || '模型'} · ${ai.provider || 'openai-compatible'}`;
    }
}

function renderSessions() {
    const container = $('#session-list');
    if (!state.sessions.length) {
        container.innerHTML = '<p class="sidebar-empty">还没有对话。提出第一个问题吧。</p>';
        return;
    }
    container.innerHTML = state.sessions.map((session) => {
        const active = session.id === state.activeSessionId ? ' active' : '';
        const mark = MODES[session.mode] ? MODES[session.mode].label.slice(0, 1) : '学';
        return `
            <button class="session-item${active}" type="button" data-id="${escapeHtml(session.id)}">
                <span class="session-mark">${escapeHtml(mark)}</span>
                <span class="session-copy">
                    <strong>${escapeHtml(session.title || '新的学习对话')}</strong>
                    <small>${escapeHtml(session.preview || '')}</small>
                </span>
            </button>`;
    }).join('');
}

function renderContext() {
    const stats = state.stats || {};
    const todayMinutes = stats.todayMinutes || 0;
    const goal = 30;
    const ratio = Math.max(0, Math.min(1, todayMinutes / goal));
    const circumference = 2 * Math.PI * 52;
    $('#today-ring').style.strokeDashoffset = String(circumference * (1 - ratio));
    $('#today-minutes').textContent = String(todayMinutes);
    $('#streak-days').innerHTML = `${stats.streakDays || 0}<small> 天</small>`;
    $('#quiz-accuracy').innerHTML = `${stats.quizAccuracy || 0}<small>%</small>`;

    if (todayMinutes === 0) {
        $('#focus-title').textContent = '从一个好问题开始';
        $('#focus-note').textContent = '建议先投入 25 分钟，完成一次完整的提问与复述。';
    } else if (todayMinutes < goal) {
        $('#focus-title').textContent = '节奏正在形成';
        $('#focus-note').textContent = `再投入约 ${goal - todayMinutes} 分钟，就完成今天的一个专注块。`;
    } else {
        $('#focus-title').textContent = '今天已经达标';
        $('#focus-note').textContent = '去做一次无提示回忆，把今天的内容真正留下来。';
    }

    const topics = state.topics.slice(0, 3);
    $('#context-topics').innerHTML = topics.length
        ? topics.map((topic) => `
            <div class="topic-row">
                <span title="${escapeHtml(topic.topic)}">${escapeHtml(topic.topic)}</span>
                <b>${topic.mastery}%</b>
                <div class="topic-track"><i style="width:${Math.max(3, Math.min(100, topic.mastery))}%"></i></div>
            </div>`).join('')
        : '<p class="context-empty">完成一次测验后，这里会出现你的掌握度。</p>';

    const plan = state.plan || state.plans[0];
    $('#context-plan').innerHTML = plan
        ? `<button class="context-plan-card" type="button" data-open-plan>
                <span class="plan-mini-tag">当前路线 · ${plan.weeks} 周</span>
                <strong>${escapeHtml(plan.goal)}</strong>
                <small>每周 ${plan.weeklyHours} 小时 · 生成于 ${relativeTime(plan.createdAt)}</small>
                <div class="mini-progress"><i></i></div>
           </button>`
        : '<p class="context-empty">还没有生成学习路线。</p>';
}

function renderProgress() {
    const stats = state.stats || {};
    const accuracy = stats.quizAccuracy || 0;
    const total = stats.quizTotal || 0;
    const correct = stats.quizCorrect || 0;

    $('#progress-streak').innerHTML = `${stats.streakDays || 0}<small> 天</small>`;
    $('#progress-week').innerHTML = `${stats.weekMinutes || 0}<small> 分钟</small>`;
    $('#progress-accuracy').innerHTML = `${accuracy}<small>%</small>`;
    $('#progress-topics').innerHTML = `${stats.topicsTracked || 0}<small> 个</small>`;
    $('#progress-quiz-detail').textContent = total
        ? `累计答对 ${correct} / ${total} 题。`
        : '还没有测验记录。';
    $('#total-minutes').innerHTML = `${stats.totalMinutes || 0}<small> 分钟</small>`;
    $('#quiz-stamp').innerHTML = `${accuracy}<small>%</small>`;
    $('#chart-total').textContent = `${stats.weekMinutes || 0} 分钟`;

    const maxMinutes = Math.max(30, ...state.weekly.map((point) => point.minutes || 0));
    $('#week-chart').innerHTML = state.weekly.length
        ? state.weekly.map((point) => {
            const height = Math.max(4, Math.round(((point.minutes || 0) / maxMinutes) * 100));
            return `
                <div class="day-bar${point.today ? ' today' : ''}" title="${escapeHtml(point.date)} · ${point.minutes} 分钟">
                    <span class="day-bar-value">${point.minutes || 0}</span>
                    <div class="day-bar-track">
                        <span class="day-bar-fill" style="height:${height}%"></span>
                    </div>
                    <span class="day-bar-label">${escapeHtml(point.today ? '今天' : point.label)}</span>
                </div>`;
        }).join('')
        : '<p class="context-empty">还没有本周数据。</p>';

    $('#mastery-list').innerHTML = state.topics.length
        ? state.topics.map((topic) => `
            <div class="mastery-item">
                <strong title="${escapeHtml(topic.topic)}">${escapeHtml(topic.topic)}</strong>
                <span>${topic.mastery}%</span>
                <div class="mastery-track"><i style="width:${Math.max(3, Math.min(100, topic.mastery))}%"></i></div>
            </div>`).join('')
        : '<p class="context-empty">完成测验后，这里会生成知识地图。</p>';

    $('#activity-list').innerHTML = state.activity.length
        ? state.activity.map((item) => {
            const kind = item.kind || 'chat';
            const labels = {
                chat: ['学习对话', 'chat'],
                plan: ['生成学习路线', 'map'],
                quiz: ['完成主题测验', 'target'],
            };
            const [label, iconName] = labels[kind] || labels.chat;
            return `
                <div class="activity-item">
                    <span class="activity-icon ${escapeHtml(kind)}">${icon(iconName)}</span>
                    <span class="activity-copy">
                        <strong>${label} · ${escapeHtml(item.topic || '未命名主题')}</strong>
                        <span>${item.minutes} 分钟 · ${escapeHtml(kind === 'quiz' ? '即时解析' : '学习记录')}</span>
                    </span>
                    <span class="activity-time">${relativeTime(item.createdAt)}</span>
                </div>`;
        }).join('')
        : '<p class="context-empty">还没有学习记录。</p>';

    $('#route-list').innerHTML = state.plans.length
        ? state.plans.map((plan) => `
            <button class="route-item" type="button" data-route-id="${escapeHtml(plan.id)}">
                <span class="route-week">${plan.weeks}W</span>
                <span class="route-copy">
                    <strong>${escapeHtml(plan.goal)}</strong>
                    <span>${plan.milestones.length} 个阶段 · ${relativeTime(plan.createdAt)}</span>
                </span>
                <span class="context-arrow">${icon('arrowUpRight')}</span>
            </button>`).join('')
        : '<p class="context-empty">还没有生成学习路线。</p>';

    $$('.route-item').forEach((button) => {
        button.addEventListener('click', () => {
            const plan = state.plans.find((item) => item.id === button.dataset.routeId);
            if (plan) {
                state.plan = plan;
                renderPlan(plan);
                switchView('plan');
            }
        });
    });
}

function renderPlanHistory() {
    const container = $('#plan-history');
    const count = state.plans.length;
    $('#plan-history-count').textContent = String(count);
    if (!count) {
        container.innerHTML = '<p class="context-empty">还没有历史路线。</p>';
        return;
    }
    container.innerHTML = state.plans.map((plan) => `
        <button class="history-item${state.plan && state.plan.id === plan.id ? ' active' : ''}"
                type="button" data-id="${escapeHtml(plan.id)}">
            <span>${escapeHtml(plan.goal)}</span>
            <small>${plan.weeks} 周</small>
        </button>`).join('');
    updatePlanCount();
}

function updatePlanCount() {
    $('#plan-count').textContent = String(state.planCount || state.plans.length || 0);
}

function renderPlan(plan, scroll = true) {
    state.plan = plan;
    const container = $('#plan-result');
    const levelLabels = {
        beginner: '零基础',
        basic: '有一些基础',
        intermediate: '进阶',
        advanced: '精进',
    };
    const sourceLabel = plan.source === 'ai' ? 'AI 生成' : '本地演示路线';

    container.innerHTML = `
        <div class="plan-hero">
            <div class="plan-hero-top"><span class="status-dot"></span> ${sourceLabel} · ${plan.weeks} 周路线</div>
            <h2>${escapeHtml(plan.goal)}</h2>
            <p>${escapeHtml(plan.overview || '')}</p>
            <div class="plan-badges">
                <span class="plan-badge accent">${levelLabels[plan.level] || escapeHtml(plan.level)}</span>
                <span class="plan-badge">每周 ${plan.weeklyHours} 小时</span>
                <span class="plan-badge">${plan.weeks} 个阶段</span>
                <span class="plan-badge">${plan.milestones.reduce((total, item) => total + item.outcomes.length, 0)} 项验收</span>
            </div>
        </div>
        <div class="timeline">
            ${plan.milestones.map((milestone) => `
                <article class="week-card">
                    <div class="week-index">
                        <span>WEEK</span>
                        <strong>${String(milestone.week).padStart(2, '0')}</strong>
                    </div>
                    <div class="week-body">
                        <div class="week-head">
                            <h3>${escapeHtml(milestone.title)}</h3>
                            <span class="week-hours">约 ${Math.max(1, Math.round(plan.weeklyHours / 2))} 小时实践</span>
                        </div>
                        <p class="week-focus">${escapeHtml(milestone.focus)}</p>
                        <div class="week-columns">
                            <div class="week-section">
                                <h4>本周验收</h4>
                                <ul>${milestone.outcomes.map((item) => `<li>${escapeHtml(item)}</li>`).join('')}</ul>
                            </div>
                            <div class="week-section practice">
                                <h4>练习方式</h4>
                                <ul>${milestone.practice.map((item) => `<li>${escapeHtml(item)}</li>`).join('')}</ul>
                            </div>
                        </div>
                    </div>
                </article>`).join('')}
        </div>
        <div class="plan-tips">
            <div class="plan-tips-head">${icon('spark')} 执行提醒</div>
            <ul>${plan.tips.map((tip) => `<li>${escapeHtml(tip)}</li>`).join('')}</ul>
        </div>`;

    $('#plan-empty').hidden = true;
    container.hidden = false;
    syncPlanForm(plan);
    renderPlanHistory();
    renderContext();
    if (scroll) {
        revealWhenBelow(container);
    }
}

function syncPlanForm(plan) {
    if (!plan) return;
    $('#plan-goal').value = plan.goal || '';
    $('#plan-level').value = plan.level || 'beginner';
    $('#plan-hours').value = plan.weeklyHours || 6;
    const weeks = String(plan.weeks || 6);
    const select = $('#plan-weeks');
    if (![...select.options].some((option) => option.value === weeks)) {
        const option = document.createElement('option');
        option.value = weeks;
        option.textContent = `${weeks} 周`;
        select.appendChild(option);
    }
    select.value = weeks;
}

function revealWhenBelow(element) {
    const rect = element.getBoundingClientRect();
    if (window.innerWidth <= 840 || rect.top > window.innerHeight * 0.55) {
        element.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
}

async function generatePlan(event) {
    event.preventDefault();
    const goal = $('#plan-goal').value.trim();
    if (!goal) {
        toast('先写下你想学会什么');
        $('#plan-goal').focus();
        return;
    }
    const button = $('#plan-submit');
    if (button.disabled) return;
    setLoading(button, true);

    try {
        const plan = await api('api/plan', {
            method: 'POST',
            body: {
                goal,
                level: $('#plan-level').value,
                weeklyHours: Number($('#plan-hours').value) || 6,
                weeks: Number($('#plan-weeks').value) || 6,
            },
        });
        state.plan = plan;
        state.plans = [plan, ...state.plans.filter((item) => item.id !== plan.id)].slice(0, 6);
        state.planCount = Math.max(state.planCount + 1, state.plans.length);
        renderPlan(plan);
        updatePlanCount();
        renderPlanHistory();
        renderContext();
        toast('学习路线已生成');
        refreshStudio();
    } catch (error) {
        toast(error.message || '路线生成失败，请稍后再试', true);
    } finally {
        setLoading(button, false);
    }
}

async function startQuiz() {
    const topic = $('#quiz-topic').value.trim();
    if (!topic) {
        toast('先输入这次要测验的主题');
        $('#quiz-topic').focus();
        return;
    }
    const button = $('#quiz-submit');
    if (button.disabled) return;
    const difficulty = $('#quiz-difficulty .active')?.dataset.value || 'medium';
    const count = Number($('#quiz-count .active')?.dataset.value || 5);
    state.quizConfig = { topic, difficulty, count };
    setLoading(button, true);

    try {
        const quiz = await api('api/quiz', {
            method: 'POST',
            body: { topic, difficulty, count },
        });
        state.quiz = quiz;
        state.quizAnswers = new Array(quiz.questions.length).fill(null);
        state.quizIndex = 0;
        state.quizResult = null;
        $('#quiz-empty').hidden = true;
        $('#quiz-result').hidden = true;
        $('#quiz-run').hidden = false;
        renderQuizQuestion();
        toast('诊断题已生成，凭直觉作答吧');
    } catch (error) {
        toast(error.message || '题目生成失败，请稍后再试', true);
    } finally {
        setLoading(button, false);
    }
}

function renderQuizQuestion() {
    const quiz = state.quiz;
    if (!quiz) return;
    const question = quiz.questions[state.quizIndex];
    const selected = state.quizAnswers[state.quizIndex];
    const total = quiz.questions.length;

    $('#quiz-progress-label').textContent = `第 ${state.quizIndex + 1} 题 / 共 ${total} 题`;
    $('#quiz-topic-label').textContent = quiz.topic;
    $('#quiz-progress-bar').style.width = `${((state.quizIndex + 1) / total) * 100}%`;
    $('#quiz-question').textContent = question.question;
    $('#quiz-options').innerHTML = question.options.map((option, index) => {
        const active = selected === index ? ' selected' : '';
        return `
            <button class="quiz-option${active}" type="button" data-index="${index}">
                <span class="option-letter">${String.fromCharCode(65 + index)}</span>
                <span class="option-text">${escapeHtml(option)}</span>
            </button>`;
    }).join('');

    $('#quiz-back').disabled = state.quizIndex === 0;
    const isLast = state.quizIndex === total - 1;
    $('#quiz-next').innerHTML = `<span>${isLast ? '提交答案' : '下一题'}</span><span class="button-icon">${icon(isLast ? 'check' : 'arrowRight')}</span>`;
}

function selectQuizOption(index) {
    state.quizAnswers[state.quizIndex] = index;
    $$('#quiz-options .quiz-option').forEach((option, optionIndex) => {
        option.classList.toggle('selected', optionIndex === index);
    });
}

function previousQuizQuestion() {
    if (state.quizIndex > 0) {
        state.quizIndex -= 1;
        renderQuizQuestion();
    }
}

async function nextQuizQuestion() {
    if (state.quizAnswers[state.quizIndex] === null) {
        toast('先选一个答案，不确定也请选最接近的');
        return;
    }
    if (state.quizIndex < state.quiz.questions.length - 1) {
        state.quizIndex += 1;
        renderQuizQuestion();
        return;
    }
    await submitQuiz();
}

async function submitQuiz() {
    const unanswered = state.quizAnswers.findIndex((answer) => answer === null);
    if (unanswered >= 0) {
        toast(`第 ${unanswered + 1} 题还没有作答`);
        state.quizIndex = unanswered;
        renderQuizQuestion();
        return;
    }
    const button = $('#quiz-next');
    if (button.disabled) return;
    setLoading(button, true);
    try {
        const result = await api('api/quiz/grade', {
            method: 'POST',
            body: { quizId: state.quiz.id, answers: state.quizAnswers },
        });
        state.quizResult = result;
        $('#quiz-run').hidden = true;
        $('#quiz-empty').hidden = true;
        $('#quiz-result').hidden = false;
        renderQuizResult(result);
        refreshStudio();
        toast(`已完成测验 · ${result.correct} / ${result.total} 题`);
    } catch (error) {
        toast(error.message || '提交失败，请稍后再试', true);
    } finally {
        setLoading(button, false);
    }
}

function renderQuizResult(result) {
    const score = result.score;
    const title = score >= 80 ? '理解已经成形，继续加深。' : score >= 60 ? '骨架有了，来补几处缝隙。' : '找到入口，比答对更重要。';
    const note = score >= 80
        ? '这次的表现不错。下一步可以尝试更难的应用题，或用费曼法讲给别人听。'
        : score >= 60
            ? '你已经建立了基本结构，错题暴露的是可修补的边界。先看解析，再间隔一天重做。'
            : '不要急着重复刷题。先回到每个错题涉及的概念，用一句话解释它，再重新测验。';

    const wrongFirst = result.reviews.findIndex((review) => !review.correct);
    const openIndex = wrongFirst >= 0 ? wrongFirst : 0;

    $('#quiz-result').innerHTML = `
        <div class="result-hero">
            <div class="score-ring" style="--score:${score}">
                <div class="score-ring-copy">
                    <strong>${score}</strong>
                    <span>分</span>
                </div>
            </div>
            <div class="result-copy">
                <span class="result-kicker">DIAGNOSTIC COMPLETE · ${escapeHtml(result.topic)}</span>
                <h2>${title}</h2>
                <p>${note} 本次答对 ${result.correct} / ${result.total} 题。</p>
            </div>
        </div>
        <div class="result-actions">
            <button class="primary-button compact" type="button" data-quiz-retry>
                <span>再测一次</span><span class="button-icon">${icon('rotate')}</span>
            </button>
            <button class="ghost-button" type="button" data-quiz-reset>换个主题</button>
        </div>
        <div class="review-head">
            <h3>逐题回看</h3>
            <span>${result.reviews.filter((review) => review.correct).length} 题答对 · 点击展开解析</span>
        </div>
        <div class="review-list">
            ${result.reviews.map((review, index) => `
                <article class="review-item${review.correct ? '' : ' wrong'}${index === openIndex ? ' open' : ''}">
                    <button class="review-summary" type="button" data-review="${index}">
                        <span class="review-status">${icon(review.correct ? 'check' : 'x')}</span>
                        <span class="review-summary-text">
                            <strong>${escapeHtml(review.question)}</strong>
                            <span>${review.correct ? '回答正确' : review.selectedIndex < 0 ? '未作答' : '回答错误'} · 你的答案 ${review.selectedIndex < 0 ? '—' : String.fromCharCode(65 + review.selectedIndex)} · 正确答案 ${String.fromCharCode(65 + review.correctIndex)}</span>
                        </span>
                        <span class="review-chevron">${icon('chevronRight')}</span>
                    </button>
                    <div class="review-detail">
                        <div class="review-answer">
                            <span class="answer-pill ${review.correct ? 'ok' : 'bad'}">你的答案：${review.selectedIndex < 0 ? '未作答' : `${String.fromCharCode(65 + review.selectedIndex)}. ${escapeHtml(review.options[review.selectedIndex])}`}</span>
                            <span class="answer-pill ok">正确答案：${String.fromCharCode(65 + review.correctIndex)}. ${escapeHtml(review.options[review.correctIndex])}</span>
                        </div>
                        <p class="review-explanation">${escapeHtml(review.explanation)}</p>
                    </div>
                </article>`).join('')}
        </div>`;
    revealWhenBelow($('#quiz-result'));
}

function handleQuizResultClick(event) {
    const review = event.target.closest('[data-review]');
    if (review) {
        const item = review.closest('.review-item');
        if (item) item.classList.toggle('open');
        return;
    }
    if (event.target.closest('[data-quiz-retry]')) {
        $('#quiz-topic').value = state.quizConfig.topic;
        syncQuizControls();
        startQuiz();
        return;
    }
    if (event.target.closest('[data-quiz-reset]')) {
        state.quiz = null;
        state.quizResult = null;
        state.quizAnswers = [];
        $('#quiz-result').hidden = true;
        $('#quiz-run').hidden = true;
        $('#quiz-empty').hidden = false;
        $('#quiz-topic').focus();
    }
}

function syncQuizControls() {
    $$('#quiz-difficulty button').forEach((button) => {
        button.classList.toggle('active', button.dataset.value === state.quizConfig.difficulty);
    });
    $$('#quiz-count button').forEach((button) => {
        button.classList.toggle('active', Number(button.dataset.value) === state.quizConfig.count);
    });
}

function renderQuizStage() {
    if (state.quizResult) {
        $('#quiz-empty').hidden = true;
        $('#quiz-run').hidden = true;
        $('#quiz-result').hidden = false;
        return;
    }
    if (state.quiz) {
        $('#quiz-empty').hidden = true;
        $('#quiz-result').hidden = true;
        $('#quiz-run').hidden = false;
        renderQuizQuestion();
        return;
    }
    $('#quiz-empty').hidden = false;
    $('#quiz-run').hidden = true;
    $('#quiz-result').hidden = true;
}

function switchView(view, pushHash = true) {
    if (!VIEW_META[view]) view = 'chat';
    state.view = view;
    closeSidebar();

    $$('.nav-item').forEach((item) => item.classList.toggle('active', item.dataset.view === view));
    $$('.view').forEach((section) => section.classList.toggle('active', section.id === `view-${view}`));
    $('#crumb-title').textContent = VIEW_META[view].crumb;
    document.title = `${VIEW_META[view].title} · 知序 AI 学习工作室`;

    if (pushHash) {
        history.replaceState(null, '', `#${view}`);
    }

    if (view === 'plan') {
        if (state.plan) renderPlan(state.plan, false);
        updatePlanCount();
        renderPlanHistory();
    }
    if (view === 'quiz') {
        renderQuizStage();
    }
    if (view === 'progress') {
        renderProgress();
        refreshStudio();
    }

    const page = $(`#view-${view}`);
    if (page && view !== 'chat') {
        page.scrollTop = 0;
    }
    if (view === 'guide') {
        requestAnimationFrame(() => setActiveGuideLink('guide-start'));
    }
}

function setActiveGuideLink(id) {
    $$('[data-guide-link]').forEach((link) => {
        link.classList.toggle('active', link.dataset.guideLink === id);
    });
}

function updateGuideToc() {
    const view = $('#view-guide');
    if (!view) return;
    const threshold = view.getBoundingClientRect().top + 96;
    let current = 'guide-start';
    $$('.guide-section').forEach((section) => {
        if (section.getBoundingClientRect().top <= threshold) {
            current = section.id;
        }
    });
    setActiveGuideLink(current);
}

function closeSidebar() {
    document.body.classList.remove('sidebar-open');
}

function newSession() {
    if (state.sending) return;
    state.activeSessionId = null;
    state.plan = state.plans[0] || state.plan;
    state.mode = 'tutor';
    state.quiz = null;
    state.quizResult = null;
    $('#message-list').innerHTML = '';
    $('#welcome').hidden = false;
    $('#message-input').value = '';
    autoGrow();
    setMode('tutor');
    renderSessions();
    switchView('chat');
    $('#message-input').focus();
    toast('已开启新的学习对话');
}

function setMode(mode) {
    if (!MODES[mode]) mode = 'tutor';
    state.mode = mode;
    $$('.mode-btn').forEach((button) => button.classList.toggle('active', button.dataset.mode === mode));
    $('#mode-note').textContent = MODES[mode].note;
    $('#message-input').placeholder = MODES[mode].placeholder;
}

function handleQuickAction(button) {
    const action = button.dataset.quick;
    if (action === 'chat') {
        switchView('chat');
        setMode(button.dataset.mode || 'tutor');
        sendMessage(button.dataset.prompt || '');
        return;
    }
    if (action === 'plan') {
        switchView('plan');
        $('#plan-goal').value = button.dataset.goal || '';
        $('#plan-weeks').value = button.dataset.weeks || '6';
        setTimeout(() => $('#plan-goal').focus(), 350);
        return;
    }
    if (action === 'quiz') {
        switchView('quiz');
        $('#quiz-topic').value = button.dataset.topic || '';
        setTimeout(() => $('#quiz-topic').focus(), 350);
    }
}

async function sendMessage(rawText) {
    const text = (rawText || '').trim();
    if (!text || state.sending) return;
    if (state.view !== 'chat') switchView('chat');

    state.sending = true;
    $('#send-button').disabled = true;
    $('#welcome').hidden = true;
    $('#message-input').value = '';
    autoGrow();

    appendMessage('user', text);
    const typing = showTyping();

    try {
        const data = await api('api/chat', {
            method: 'POST',
            body: {
                sessionId: state.activeSessionId,
                mode: state.mode,
                message: text,
            },
        });
        typing.remove();
        state.activeSessionId = data.sessionId;
        state.mode = data.mode || state.mode;
        setMode(state.mode);
        appendMessage('assistant', data.reply, {
            createdAt: data.createdAt,
            followUps: data.followUps,
            degraded: data.degraded,
        });
        refreshStudio();
    } catch (error) {
        typing.remove();
        appendMessage('assistant', `抱歉，刚才没有连上 AI 服务。\n\n> ${error.message || '请稍后重试，或检查服务是否启动。'}`, {
            degraded: false,
            isError: true,
        });
        toast(error.message || '发送失败，请稍后再试', true);
    } finally {
        state.sending = false;
        $('#send-button').disabled = false;
        $('#message-input').focus();
    }
}

function appendMessage(role, content, options = {}) {
    const isAssistant = role === 'assistant';
    const createdAt = options.createdAt || Date.now();
    const wrapper = document.createElement('div');
    wrapper.className = `message message-${role}`;

    const avatar = isAssistant ? '知' : '你';
    const name = isAssistant ? '知序' : '你';
    const bubbleContent = isAssistant ? renderMarkdown(content) : escapeHtml(content).replace(/\n/g, '<br>');
    const degraded = options.degraded ? '<span class="message-degraded">已降级到本地演示</span>' : '';

    wrapper.innerHTML = `
        <div class="message-avatar">${avatar}</div>
        <div class="message-main">
            <div class="message-meta">
                <b>${name}</b>
                <span>${formatClock(createdAt)}</span>
                ${degraded}
            </div>
            <div class="message-bubble">${bubbleContent}</div>
            <div class="message-tools">
                <span>${isAssistant ? 'AI 生成内容，请交叉验证' : '你的提问'}</span>
                <button class="copy-button" type="button" data-content="${escapeAttribute(content)}">
                    ${icon('copy')} 复制
                </button>
            </div>
            ${options.followUps && options.followUps.length ? `
                <div class="message-followups">
                    ${options.followUps.map((item) => `<button class="followup-chip" type="button" data-prompt="${escapeAttribute(item)}">${escapeHtml(item)}</button>`).join('')}
                </div>` : ''}
        </div>`;

    $('#message-list').appendChild(wrapper);
    scrollToBottom();
    return wrapper;
}

function showTyping() {
    const wrapper = document.createElement('div');
    wrapper.className = 'message message-assistant';
    wrapper.innerHTML = `
        <div class="message-avatar">知</div>
        <div class="message-main">
            <div class="message-meta"><b>知序</b><span>正在组织思路</span></div>
            <div class="message-bubble typing-bubble">
                <span class="typing-dot"></span><span class="typing-dot"></span><span class="typing-dot"></span>
            </div>
        </div>`;
    $('#message-list').appendChild(wrapper);
    scrollToBottom();
    return wrapper;
}

function scrollToBottom() {
    const conversation = $('#conversation');
    requestAnimationFrame(() => {
        conversation.scrollTop = conversation.scrollHeight;
    });
}

async function loadSession(id) {
    if (!id || state.sending) return;
    try {
        const data = await api(`api/history?sessionId=${encodeURIComponent(id)}`);
        state.activeSessionId = data.id;
        state.mode = data.mode || 'tutor';
        setMode(state.mode);
        $('#welcome').hidden = true;
        $('#message-list').innerHTML = '';
        data.messages.forEach((message) => {
            appendMessage(message.role, message.content, { createdAt: message.createdAt });
        });
        switchView('chat');
        renderSessions();
        scrollToBottom();
    } catch (error) {
        toast(error.message || '无法读取这段对话', true);
    }
}

async function api(path, options = {}) {
    const request = {
        method: options.method || 'GET',
        headers: { Accept: 'application/json' },
    };
    if (options.body !== undefined) {
        request.headers['Content-Type'] = 'application/json; charset=utf-8';
        request.body = JSON.stringify(options.body);
    }
    const response = await fetch(path, request);
    let body = null;
    try {
        body = await response.json();
    } catch (error) {
        // 非 JSON 响应会在下方统一处理
    }
    if (!response.ok || !body || body.ok === false) {
        const message = body && body.error ? body.error : `请求失败（HTTP ${response.status}）`;
        throw new Error(message);
    }
    return body.data;
}

function autoGrow() {
    const input = $('#message-input');
    input.style.height = 'auto';
    input.style.height = `${Math.min(input.scrollHeight, 150)}px`;
}

function setLoading(button, loading) {
    button.disabled = loading;
    button.classList.toggle('is-loading', loading);
}

function toast(message, error = false) {
    const element = $('#toast');
    element.textContent = message;
    element.classList.toggle('error', error);
    element.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => element.classList.remove('show'), 3200);
}

function copyText(text) {
    if (!text) return;
    const fallback = () => {
        const area = document.createElement('textarea');
        area.value = text;
        area.style.position = 'fixed';
        area.style.opacity = '0';
        document.body.appendChild(area);
        area.select();
        try {
            document.execCommand('copy');
            toast('已复制');
        } catch (error) {
            toast('复制失败，请手动选择文本', true);
        }
        area.remove();
    };
    if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(text).then(() => toast('已复制')).catch(fallback);
    } else {
        fallback();
    }
}

/* =========================================================
   Markdown（先整体转义，再生成受限 HTML）
   ========================================================= */

function renderMarkdown(raw) {
    const text = escapeHtml(raw || '');
    const lines = text.split('\n');
    let html = '';
    let paragraph = [];
    let list = null;
    let code = null;
    let codeLang = '';

    const flushParagraph = () => {
        if (paragraph.length) {
            html += `<p>${inlineMarkdown(paragraph.join(' '))}</p>`;
            paragraph = [];
        }
    };
    const closeList = () => {
        if (list) {
            html += `</${list}>`;
            list = null;
        }
    };

    for (const line of lines) {
        if (code !== null) {
            if (line.trim().startsWith('```')) {
                html += `<pre><code${codeLang ? ` class="language-${codeLang}"` : ''}>${code.join('\n')}</code></pre>`;
                code = null;
                codeLang = '';
            } else {
                code.push(line);
            }
            continue;
        }

        if (line.trim().startsWith('```')) {
            flushParagraph();
            closeList();
            code = [];
            codeLang = line.trim().slice(3).trim().replace(/[^a-zA-Z0-9_-]/g, '');
            continue;
        }

        if (!line.trim()) {
            flushParagraph();
            closeList();
            continue;
        }

        let match = line.match(/^###\s+(.*)$/);
        if (match) {
            flushParagraph();
            closeList();
            html += `<h3>${inlineMarkdown(match[1])}</h3>`;
            continue;
        }

        match = line.match(/^##\s+(.*)$/);
        if (match) {
            flushParagraph();
            closeList();
            html += `<h3>${inlineMarkdown(match[1])}</h3>`;
            continue;
        }

        match = line.match(/^>\s?(.*)$/);
        if (match) {
            flushParagraph();
            closeList();
            html += `<blockquote>${inlineMarkdown(match[1])}</blockquote>`;
            continue;
        }

        match = line.match(/^[-*]\s+(.*)$/);
        if (match) {
            flushParagraph();
            if (list !== 'ul') {
                closeList();
                html += '<ul>';
                list = 'ul';
            }
            html += `<li>${inlineMarkdown(match[1])}</li>`;
            continue;
        }

        match = line.match(/^\d+\.\s+(.*)$/);
        if (match) {
            flushParagraph();
            if (list !== 'ol') {
                closeList();
                html += '<ol>';
                list = 'ol';
            }
            html += `<li>${inlineMarkdown(match[1])}</li>`;
            continue;
        }

        closeList();
        paragraph.push(line.trim());
    }

    if (code !== null) {
        html += `<pre><code>${code.join('\n')}</code></pre>`;
    }
    flushParagraph();
    closeList();
    return html;
}

function inlineMarkdown(text) {
    const codeTokens = [];
    let value = text.replace(/`([^`]+)`/g, (_, code) => {
        codeTokens.push(code);
        return `\u0000${codeTokens.length - 1}\u0000`;
    });
    value = value.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
    value = value.replace(/(^|[^*])\*([^*]+)\*(?!\*)/g, '$1<em>$2</em>');
    value = value.replace(/\[([^\]]+)]\((https?:\/\/[^\s)]+)\)/g,
        '<a href="$2" target="_blank" rel="noopener noreferrer">$1</a>');
    value = value.replace(/\u0000(\d+)\u0000/g, (_, index) => `<code>${codeTokens[Number(index)]}</code>`);
    return value;
}

function escapeHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function escapeAttribute(value) {
    return escapeHtml(value).replace(/\n/g, '&#10;');
}

/* =========================================================
   Dates
   ========================================================= */

function formatClock(timestamp) {
    const date = new Date(timestamp);
    return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
}

function relativeTime(timestamp) {
    if (!timestamp) return '刚刚';
    const date = new Date(timestamp);
    const now = new Date();
    const diff = now.getTime() - date.getTime();
    if (diff < 60_000) return '刚刚';
    if (diff < 3_600_000) return `${Math.floor(diff / 60_000)} 分钟前`;

    const sameDay = (a, b) => a.getFullYear() === b.getFullYear()
        && a.getMonth() === b.getMonth()
        && a.getDate() === b.getDate();

    if (sameDay(date, now)) {
        return `今天 ${formatClock(timestamp)}`;
    }
    const yesterday = new Date(now);
    yesterday.setDate(now.getDate() - 1);
    if (sameDay(date, yesterday)) {
        return `昨天 ${formatClock(timestamp)}`;
    }
    return `${date.getMonth() + 1} 月 ${date.getDate()} 日`;
}
