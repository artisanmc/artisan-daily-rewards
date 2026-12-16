import { createModuleI18n as se, useProject as V, useItemTexture as oe, McText as F, ItemValueInput as le, ActionChainEditor as re, useContentLang as de, textValue as Y, projectLangs as ce, injectModuleStyles as ue } from "@artisan/editor-sdk";
import { jsxs as d, jsx as s, Fragment as Z } from "react/jsx-runtime";
import { useState as me } from "react";
const pe = 28, ye = 7, fe = "with_default_day";
function M(e) {
  return e.with_default_day === !0;
}
function J(e, t) {
  const a = t[fe];
  return typeof a == "boolean" ? a : M(e);
}
function f(e) {
  return e && typeof e == "object" && !Array.isArray(e) ? e : void 0;
}
function D(e) {
  const t = Number(e.cycle_length);
  return Number.isInteger(t) && t >= 1 ? t : pe;
}
function _(e) {
  const t = /* @__PURE__ */ new Map();
  for (const [a, i] of Object.entries(f(e.days) ?? {})) {
    const n = Number(a);
    Number.isInteger(n) && n >= 1 && t.set(n, f(i) ?? {});
  }
  return t;
}
function ge(e) {
  const t = D(e), a = _(e), i = f(e.default_day);
  return Array.from({ length: t }, (n, o) => {
    const r = o + 1, l = a.get(r), y = l !== void 0 && i !== void 0 && J(e, l);
    return { day: r, own: l !== void 0, reward: l ?? i, stacks: y };
  });
}
function he(e) {
  const t = D(e);
  return [..._(e).keys()].filter((a) => a > t).sort((a, i) => a - i);
}
function be(e, t, a) {
  const i = Object.entries(f(e.days) ?? {}).filter(([n]) => Number(n) !== t);
  return a !== void 0 && i.push([String(t), a]), i.sort(([n], [o]) => Number(n) - Number(o)), Object.fromEntries(i);
}
function ve(e) {
  return e === void 0 ? e : JSON.parse(JSON.stringify(e));
}
function ke(e) {
  if (typeof e == "string") return e;
  const t = f(e), a = t?.extends ?? t?.item ?? t?.material;
  return typeof a == "string" ? a : "";
}
function we(e) {
  const t = f(e)?.count;
  return typeof t == "number" && t > 1 ? t : 1;
}
function xe(e) {
  return Array.isArray(e?.actions) ? e.actions.length : 0;
}
function Ne(e, t, a) {
  const i = f(e)?.title;
  if (typeof i == "string") return i;
  const n = f(i);
  if (!n) return "";
  if (typeof n.key == "string") return a(n.key);
  const o = n[t];
  if (typeof o == "string") return o;
  const r = Object.values(n).find((l) => typeof l == "string");
  return typeof r == "string" ? r : "";
}
function Ae(e, t) {
  const a = ve(e), i = f(a?.icon);
  if (!i) return a;
  for (const n of ["title", "lore"]) {
    const o = f(i[n]);
    o && typeof o.key == "string" && (i[n] = t(o.key));
  }
  return a;
}
function L(e) {
  const t = Number(e);
  return Number.isInteger(t) && t >= 1 ? t : 0;
}
function G(e) {
  const t = e.milestones;
  return Array.isArray(t) ? t.map((a) => f(a) ?? {}) : [];
}
function q(e) {
  const t = L(e.at), a = L(e.every);
  if (t > 0) return { at: t, every: 0, from: 0, icon: e.icon, actions: e.actions };
  if (a > 0) return { at: 0, every: a, from: L(e.from) || a, icon: e.icon, actions: e.actions };
}
function A(e) {
  return G(e).map(q).filter((t) => t !== void 0);
}
function Te(e, t) {
  return t < 1 ? !1 : e.every === 0 ? t === e.at : t >= e.from && (t - e.from) % e.every === 0;
}
function P(e, t) {
  const a = Math.max(t, 1);
  return e.every === 0 ? e.at >= a ? e.at : -1 : a <= e.from ? e.from : e.from + Math.ceil((a - e.from) / e.every) * e.every;
}
function ze(e, t) {
  return e.filter((a) => Te(a, t));
}
function B(e, t, a) {
  const i = [], n = e.map((o) => P(o, t));
  for (; i.length < a; ) {
    const o = n.filter((l) => l > 0);
    if (o.length === 0) break;
    const r = Math.min(...o);
    for (let l = 0; l < n.length && i.length < a; l++) {
      if (n[l] !== r) continue;
      const y = e[l];
      i.push({ streak: r, milestone: y }), n[l] = y.every > 0 ? P(y, r + 1) : -1;
    }
  }
  return i;
}
function _e(e) {
  return e.length > 0 && !e.some((t) => t.every > 0);
}
function Q(e, t) {
  return e.every === 0 ? t("milestoneAt", { at: e.at }) : e.from === e.every ? t("milestoneEvery", { every: e.every }) : t("milestoneEveryFrom", { every: e.every, from: e.from });
}
const He = "daily:calendar", $ = "daily:status", K = "daily:milestones", Se = 28, De = 200, T = 5, je = "settings/rewards", Ee = "rewards", Re = 7, Le = 20, W = 42, I = { material: "PAPER" }, X = 864e5;
function ee(e) {
  const t = e?.dataSources, a = t?.find((i) => String(i.id) === je) ?? t?.find((i) => String(i.id) === Ee);
  if (!(!a || a.shape !== "config"))
    return f(a.value);
}
function Ce(e) {
  if (ee(e)) return !0;
  const t = e;
  return t?.ownerModule === "daily" || String(t?.id ?? "") === "daily" || String(t?.id ?? "").endsWith(":daily");
}
function z(e, t) {
  return e < 1 ? 1 : (e - 1) % t + 1;
}
function j(e) {
  const t = f(e);
  if (!t || !("title" in t) || !te(t.title)) return e;
  const { title: a, ...i } = t;
  return i;
}
function te(e) {
  if (e == null) return !0;
  if (typeof e == "string") return e.trim() === "";
  const t = f(e);
  return t !== void 0 && Object.values(t).every(te);
}
function Me(e, t, a) {
  if (!t) return e;
  const i = (l, y) => {
    const m = f(l), u = f(m?.icon);
    if (!m || !u || f(u.title)) return l;
    const c = `${y}.icon.title`, g = {};
    typeof u.title == "string" && u.title.trim() !== "" && (g[a] = u.title);
    for (const [k, x] of Object.entries(t[c] ?? {}))
      !(k in g) && x.trim() !== "" && (g[k] = x);
    const { title: h, ...b } = u;
    return { ...m, icon: Object.keys(g).length > 0 ? { ...b, title: g } : b };
  }, n = { ...e }, o = "sources.rewards";
  e.default_day !== void 0 && (n.default_day = i(e.default_day, `${o}.default_day`));
  const r = f(e.days);
  return r && (n.days = Object.fromEntries(
    Object.entries(r).map(([l, y]) => [l, i(y, `${o}.days.${l.trim().toLowerCase()}`)])
  )), Array.isArray(e.milestones) && (n.milestones = e.milestones.map((l, y) => i(l, `${o}.milestones${y === 0 ? "" : `_${y + 1}`}`))), n;
}
function ae(e, t) {
  if (!(t < 1))
    return _(e).get(t) ?? f(e.default_day);
}
function H(e, t, a) {
  const i = e?.[t];
  if (i === void 0) return a;
  const n = Number.parseInt(String(i).trim(), 10);
  return Number.isNaN(n) ? a : n;
}
function Fe(e, t) {
  return t < 2 ? 0 : (e - 1) % t;
}
function qe(e, t, a) {
  const i = [
    { status: "claimed", streak: 1 },
    { status: "missed", streak: 0 },
    { status: "claimed", streak: 1 },
    { status: "claimed", streak: 2 },
    { status: "claimed", streak: 3 },
    { status: "covered", streak: 0 },
    { status: "available", streak: 4 }
  ], n = [];
  for (let r = -e; r < 0; r++) {
    const l = i[i.length + r];
    n.push(
      l ? {
        offset: r,
        status: l.status,
        cycleDay: l.streak > 0 ? z(l.streak, a) : 0,
        streak: l.streak
      } : { offset: r, status: "before", cycleDay: 0, streak: 0 }
    );
  }
  const o = T;
  n.push({ offset: 0, status: "available", cycleDay: z(o, a), streak: o });
  for (let r = 1; r <= t; r++)
    n.push({ offset: r, status: "upcoming", cycleDay: z(o + r, a), streak: o + r });
  return n;
}
function N(e) {
  return String(e).padStart(2, "0");
}
function Be(e, t, a) {
  const i = new Date(Date.UTC(a.getFullYear(), a.getMonth(), a.getDate()) + e.offset * X), n = ae(t, e.cycleDay), o = n?.icon != null ? j(n.icon) : I;
  return {
    id: `${i.getUTCFullYear()}-${N(i.getUTCMonth() + 1)}-${N(i.getUTCDate())}`,
    date: `${N(i.getUTCDate())}/${N(i.getUTCMonth() + 1)}`,
    offset: e.offset,
    status: e.status,
    is_today: e.offset === 0,
    is_claimed: e.status === "claimed",
    is_missed: e.status === "missed",
    is_covered: e.status === "covered",
    is_before: e.status === "before",
    is_available: e.status === "available",
    is_upcoming: e.status === "upcoming",
    cycle_day: e.cycleDay,
    has_reward: n !== void 0,
    icon: o,
    // The sample player's streak never broke: each streak that a milestone matches pays it.
    ...ne(A(t), e.streak, e.streak > 0, o)
  };
}
function ne(e, t, a, i) {
  const n = a ? ze(e, t) : [];
  return {
    streak: t,
    is_milestone: n.length > 0,
    milestone_count: n.length,
    milestone_icon: j(n.find((o) => o.icon != null)?.icon) ?? i
  };
}
function Ie(e, t, a) {
  const i = A(e);
  return B(i, T, t).map(({ streak: n, milestone: o }) => {
    const r = n - T, l = new Date(Date.UTC(a.getFullYear(), a.getMonth(), a.getDate()) + r * X);
    return {
      id: `${n}-${i.indexOf(o) + 1}`,
      streak: n,
      offset: r,
      date: `${N(l.getUTCDate())}/${N(l.getUTCMonth() + 1)}`,
      is_today: r === 0,
      repeats: o.every > 0,
      every: o.every,
      icon: o.icon != null ? j(o.icon) : I
    };
  });
}
function Oe(e, t) {
  const a = ae(t, Number(e.cycle_day) || 0), i = a?.icon != null ? j(a.icon) : I, n = ne(A(t), Number(e.streak) || 0, e.is_milestone === !0, i);
  return { ...e, has_reward: a !== void 0, icon: i, ...n, is_milestone: e.is_milestone === !0 };
}
function Ue(e, t = {}) {
  const a = B(A(t), T, 1)[0];
  return {
    id: "status",
    loaded: !0,
    streak: 4,
    // Today, not counted yet, makes it 5.
    today_streak: 5,
    longest: 12,
    total: 31,
    freezes: 0,
    freeze_max: 3,
    // Today's count reaches 5; a freeze every 7 days of streak (the default): 2 more days.
    next_freeze_in: 2,
    claimed_today: !1,
    unclaimed: 2,
    can_claim: !0,
    at_risk: !1,
    broken: !1,
    lost: 0,
    cycle_day: z(5, e),
    cycle_length: e,
    until_reset: "3h 12m",
    playtime_locked: !1,
    playtime_left: "",
    has_milestones: A(t).length > 0,
    next_milestone: a ? a.streak : 0,
    next_milestone_in: a ? a.streak - T : -1
  };
}
function Pe(e, t, a, i = /* @__PURE__ */ new Date()) {
  if (t !== He && t !== $ && t !== K || !Ce(e)) return null;
  const n = e, o = Me(ee(e) ?? {}, n?.i18nKeys, n?.defaultLang ?? "en"), r = D(o), l = a?.serverRows;
  if (t === $) {
    const c = l?.filter((g) => g.loaded === !0) ?? [];
    return c.length > 0 ? c.map((g) => ({ ...g, cycle_length: r })) : [Ue(r, o)];
  }
  if (t === K) {
    if (l && l.length > 0) return l;
    const c = Math.max(0, Math.min(De, H(a?.params, "count", Se)));
    return Ie(o, c, i);
  }
  if (l && l.length > 0) return l.map((c) => Oe(c, o));
  const y = Math.max(0, Math.min(W, H(a?.params, "past", Re))), m = Math.max(0, H(a?.params, "future", Le)), u = Math.min(Fe(z(T, r), H(a?.params, "week", 0)), m, W - y);
  return qe(y + u, m - u, r).map((c) => Be(c, o, i));
}
const $e = {
  cycleLength: "Zykluslänge",
  cycleHint: "Tage, bevor die Belohnungen wieder bei Tag 1 beginnen. Die Serie läuft weiter.",
  days: "{{count}} Tage",
  legendTitle: "Legende",
  legendOwn: "Eigene Belohnung",
  legendDefault: "Belohnung der übrigen Tage",
  defaultTitle: "Die übrigen Tage",
  defaultHint: "Was ein Tag ohne eigene Belohnung gibt.",
  defaultNone: "Keine: an diesen Tagen gibt es nichts.",
  defaultAdd: "Belohnung für die übrigen Tage hinzufügen",
  defaultRemove: "Keine Belohnung an den übrigen Tagen",
  day: "Tag {{day}}",
  ownHint: "Eigene Belohnung, anstelle der der übrigen Tage.",
  ownStackHint: "Eigene Belohnung, zusätzlich zu der der übrigen Tage.",
  stackLabel: "Mit der Belohnung der übrigen Tage",
  stackFollow: "Standard ({{mode}})",
  stackReplace: "Ersetzt sie",
  stackAdd: "Kommt hinzu",
  stackAllLabel: "Ein Tag mit eigener Belohnung",
  stackAllHint: "Ersetzt diese Belohnung oder gibt sie zusätzlich (diese zuerst). Jeder Tag kann es anders festlegen.",
  stackBadge: "Gibt auch die Belohnung der übrigen Tage",
  legendStack: "Gibt auch die Belohnung der übrigen Tage",
  inheritHint: "Dieser Tag gibt die Belohnung der übrigen Tage.",
  customize: "Diesem Tag eine eigene Belohnung geben",
  editDefault: "Belohnung der übrigen Tage bearbeiten",
  reset: "Zurück zur Belohnung der übrigen Tage",
  icon: "Symbol",
  iconHint: "Im Kalendermenü angezeigt: benenne es nach der Belohnung.",
  actions: "Aktionen",
  actionsHint: "Werden beim Abholen des Tages ausgeführt: give_item, give_money, ein Befehl… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "{{count}} Schritt(e)",
  noActions: "keine Aktion",
  outsideTitle: "Tage außerhalb des Zyklus",
  outsideHint: "Das Plugin lehnt die Datei ab, solange diese Tage aufgeführt sind: verlängere den Zyklus oder entferne sie.",
  remove: "Tag {{day}} entfernen",
  pickTitle: "Nichts ausgewählt",
  pick: "Klicke auf einen Tag, auf „Die übrigen Tage“ oder auf einen Meilenstein: seine Belohnung öffnet sich hier.",
  milestonesTitle: "Serien-Meilensteine",
  milestonesHint: "Boni zusätzlich zur Tagesbelohnung, wenn die Serie sie erreicht. Eine Unterbrechung setzt sie zurück.",
  milestonesNone: "Noch kein Meilenstein.",
  milestoneAddAt: "+ Einmal pro Serie",
  milestoneAddEvery: "+ Immer wieder",
  milestoneAt: "Bei {{at}} Tagen",
  milestoneEvery: "Alle {{every}} Tage",
  milestoneEveryFrom: "Alle {{every}} Tage ab {{from}}",
  milestoneInvalid: "Weder at noch every: das Plugin lehnt die Datei ab",
  milestoneNoRepeat: "Kein Meilenstein wiederholt sich: nach dem letzten verdient ein Spieler mehr, wenn er seine Serie abbricht, als wenn er weitermacht. Schließe mit einem „Immer wieder“-Meilenstein ab.",
  milestoneKind: "Ausgezahlt",
  milestoneOnce: "Einmal pro Serie",
  milestoneRepeat: "Immer wieder",
  milestoneAtLabel: "Bei Serie",
  milestoneEveryLabel: "Alle (Serientage)",
  milestoneFromLabel: "Ab Serie",
  milestoneFromHint: "Die erste Serie, bei der er zahlt. Leer: wie „alle“.",
  milestoneIconHint: "Im Meilenstein-Menü angezeigt: benenne es nach dem Bonus.",
  milestoneActionsHint: "Werden mit dem Abholen des Tages ausgeführt, der ihn erreicht ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Diesen Meilenstein entfernen",
  milestoneNext: "Die nächsten ab Tag 1: {{list}}"
}, Ke = {
  cycleLength: "Duración del ciclo",
  cycleHint: "Días antes de que las recompensas vuelvan a empezar en el día 1. La racha continúa.",
  days: "{{count}} días",
  legendTitle: "Leyenda",
  legendOwn: "Su propia recompensa",
  legendDefault: "Recompensa de los demás días",
  defaultTitle: "Los demás días",
  defaultHint: "Lo que da un día sin recompensa propia.",
  defaultNone: "Ninguna: esos días no hay recompensa.",
  defaultAdd: "Añadir una recompensa para los demás días",
  defaultRemove: "Sin recompensa los demás días",
  day: "Día {{day}}",
  ownHint: "Su propia recompensa, en lugar de la de los demás días.",
  ownStackHint: "Su propia recompensa, dada además de la de los demás días.",
  stackLabel: "Con la recompensa de los demás días",
  stackFollow: "Por defecto ({{mode}})",
  stackReplace: "La sustituye",
  stackAdd: "Se suma",
  stackAllLabel: "Un día con recompensa propia",
  stackAllHint: "Sustituye esta recompensa o la da también (esta primero). Cada día puede decidir otra cosa.",
  stackBadge: "También da la recompensa de los demás días",
  legendStack: "También da la recompensa de los demás días",
  inheritHint: "Este día da la recompensa de los demás días.",
  customize: "Dar a este día su propia recompensa",
  editDefault: "Editar la recompensa de los demás días",
  reset: "Volver a la recompensa de los demás días",
  icon: "Icono",
  iconHint: "Se muestra en el menú del calendario: ponle el nombre de la recompensa.",
  actions: "Acciones",
  actionsHint: "Se ejecutan al reclamar el día: give_item, give_money, un comando… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "{{count}} paso(s)",
  noActions: "ninguna acción",
  outsideTitle: "Días fuera del ciclo",
  outsideHint: "El plugin rechaza el archivo mientras estos días estén en la lista: alarga el ciclo o quítalos.",
  remove: "Quitar el día {{day}}",
  pickTitle: "Nada seleccionado",
  pick: "Haz clic en un día, en «Los demás días» o en un hito: su recompensa se abre aquí.",
  milestonesTitle: "Hitos de racha",
  milestonesHint: "Bonificaciones además de la recompensa del día, cuando la racha las alcanza. Una interrupción las reinicia.",
  milestonesNone: "Todavía no hay hitos.",
  milestoneAddAt: "+ Una vez por racha",
  milestoneAddEvery: "+ Una y otra vez",
  milestoneAt: "A los {{at}} días",
  milestoneEvery: "Cada {{every}} días",
  milestoneEveryFrom: "Cada {{every}} días desde {{from}}",
  milestoneInvalid: "Ni at ni every: el plugin rechaza el archivo",
  milestoneNoRepeat: "Ningún hito se repite: pasado el último, un jugador gana más rompiendo su racha que continuándola. Termina con un hito «una y otra vez».",
  milestoneKind: "Se da",
  milestoneOnce: "Una vez por racha",
  milestoneRepeat: "Una y otra vez",
  milestoneAtLabel: "Con una racha de",
  milestoneEveryLabel: "Cada (días de racha)",
  milestoneFromLabel: "Desde la racha",
  milestoneFromHint: "La primera racha que lo da. Vacío: igual que «cada».",
  milestoneIconHint: "Se muestra en el menú de hitos: ponle el nombre de la bonificación.",
  milestoneActionsHint: "Se ejecutan al reclamar el día que lo alcanza ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Quitar este hito",
  milestoneNext: "Próximos desde el día 1: {{list}}"
}, We = {
  cycleLength: "Długość cyklu",
  cycleHint: "Liczba dni, po której nagrody znów zaczynają się od dnia 1. Seria trwa dalej.",
  days: "Dni: {{count}}",
  legendTitle: "Legenda",
  legendOwn: "Własna nagroda",
  legendDefault: "Nagroda pozostałych dni",
  defaultTitle: "Pozostałe dni",
  defaultHint: "Co daje dzień bez własnej nagrody.",
  defaultNone: "Brak: w te dni nie ma nagrody.",
  defaultAdd: "Dodaj nagrodę dla pozostałych dni",
  defaultRemove: "Brak nagrody w pozostałe dni",
  day: "Dzień {{day}}",
  ownHint: "Własna nagroda zamiast nagrody pozostałych dni.",
  ownStackHint: "Własna nagroda, wypłacana oprócz nagrody pozostałych dni.",
  stackLabel: "Z nagrodą pozostałych dni",
  stackFollow: "Domyślnie ({{mode}})",
  stackReplace: "Zastępuje ją",
  stackAdd: "Dodaje się do niej",
  stackAllLabel: "Dzień z własną nagrodą",
  stackAllHint: "Zastępuje tę nagrodę albo wypłaca ją też (najpierw tę). Każdy dzień może ustalić inaczej.",
  stackBadge: "Wypłaca też nagrodę pozostałych dni",
  legendStack: "Wypłaca też nagrodę pozostałych dni",
  inheritHint: "Ten dzień wypłaca nagrodę pozostałych dni.",
  customize: "Daj temu dniowi własną nagrodę",
  editDefault: "Edytuj nagrodę pozostałych dni",
  reset: "Wróć do nagrody pozostałych dni",
  icon: "Ikona",
  iconHint: "Widoczna w menu kalendarza: nazwij ją od nagrody.",
  actions: "Akcje",
  actionsHint: "Uruchamiane przy odbiorze dnia: give_item, give_money, komenda… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "Kroki: {{count}}",
  noActions: "brak akcji",
  outsideTitle: "Dni poza cyklem",
  outsideHint: "Plugin odrzuca plik, dopóki te dni są na liście: wydłuż cykl albo je usuń.",
  remove: "Usuń dzień {{day}}",
  pickTitle: "Nic nie wybrano",
  pick: "Kliknij dzień, „Pozostałe dni” albo próg: jego nagroda otworzy się tutaj.",
  milestonesTitle: "Progi serii",
  milestonesHint: "Bonusy oprócz nagrody dnia, gdy seria je osiągnie. Przerwa zaczyna je od nowa.",
  milestonesNone: "Brak progów.",
  milestoneAddAt: "+ Raz na serię",
  milestoneAddEvery: "+ Raz za razem",
  milestoneAt: "Po {{at}} dniach",
  milestoneEvery: "Co {{every}} dni",
  milestoneEveryFrom: "Co {{every}} dni od {{from}}",
  milestoneInvalid: "Ani at, ani every: plugin odrzuca plik",
  milestoneNoRepeat: "Żaden próg się nie powtarza: po ostatnim gracz zyskuje więcej, przerywając serię, niż ją kontynuując. Zakończ progiem „raz za razem”.",
  milestoneKind: "Wypłacany",
  milestoneOnce: "Raz na serię",
  milestoneRepeat: "Raz za razem",
  milestoneAtLabel: "Przy serii",
  milestoneEveryLabel: "Co (dni serii)",
  milestoneFromLabel: "Od serii",
  milestoneFromHint: "Pierwsza seria, przy której jest wypłacany. Puste: tak samo jak „co”.",
  milestoneIconHint: "Widoczna w menu progów: nazwij ją od bonusu.",
  milestoneActionsHint: "Uruchamiane przy odbiorze dnia, który go osiąga ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Usuń ten próg",
  milestoneNext: "Następne od dnia 1: {{list}}"
}, Ve = {
  cycleLength: "Duração do ciclo",
  cycleHint: "Dias até as recompensas recomeçarem no dia 1. A sequência continua.",
  days: "{{count}} dias",
  legendTitle: "Legenda",
  legendOwn: "Recompensa própria",
  legendDefault: "Recompensa dos outros dias",
  defaultTitle: "Os outros dias",
  defaultHint: "O que um dia sem recompensa própria dá.",
  defaultNone: "Nenhuma: sem recompensa nesses dias.",
  defaultAdd: "Adicionar uma recompensa para os outros dias",
  defaultRemove: "Sem recompensa nos outros dias",
  day: "Dia {{day}}",
  ownHint: "Recompensa própria, no lugar da dos outros dias.",
  ownStackHint: "Recompensa própria, dada além da dos outros dias.",
  stackLabel: "Com a recompensa dos outros dias",
  stackFollow: "Padrão ({{mode}})",
  stackReplace: "Substitui",
  stackAdd: "Soma",
  stackAllLabel: "Um dia com recompensa própria",
  stackAllHint: "Substitui esta recompensa ou dá ela também (esta primeiro). Cada dia pode decidir diferente.",
  stackBadge: "Também dá a recompensa dos outros dias",
  legendStack: "Também dá a recompensa dos outros dias",
  inheritHint: "Este dia dá a recompensa dos outros dias.",
  customize: "Dar a este dia uma recompensa própria",
  editDefault: "Editar a recompensa dos outros dias",
  reset: "Voltar à recompensa dos outros dias",
  icon: "Ícone",
  iconHint: "Mostrado no menu do calendário: dê a ele o nome da recompensa.",
  actions: "Ações",
  actionsHint: "Executadas quando o dia é resgatado: give_item, give_money, um comando… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "{{count}} etapa(s)",
  noActions: "nenhuma ação",
  outsideTitle: "Dias fora do ciclo",
  outsideHint: "O plugin recusa o arquivo enquanto esses dias estiverem listados: aumente o ciclo ou remova-os.",
  remove: "Remover o dia {{day}}",
  pickTitle: "Nada selecionado",
  pick: 'Clique em um dia, em "Os outros dias" ou em um marco: a recompensa dele abre aqui.',
  milestonesTitle: "Marcos de sequência",
  milestonesHint: "Bônus além da recompensa do dia, quando a sequência chega a eles. Uma quebra os recomeça.",
  milestonesNone: "Nenhum marco ainda.",
  milestoneAddAt: "+ Uma vez por sequência",
  milestoneAddEvery: "+ De novo e de novo",
  milestoneAt: "Aos {{at}} dias",
  milestoneEvery: "A cada {{every}} dias",
  milestoneEveryFrom: "A cada {{every}} dias a partir de {{from}}",
  milestoneInvalid: "Nem at nem every: o plugin recusa o arquivo",
  milestoneNoRepeat: 'Nenhum marco se repete: depois do último, o jogador ganha mais quebrando a sequência do que continuando. Termine com um marco "de novo e de novo".',
  milestoneKind: "Dado",
  milestoneOnce: "Uma vez por sequência",
  milestoneRepeat: "De novo e de novo",
  milestoneAtLabel: "Na sequência",
  milestoneEveryLabel: "A cada (dias de sequência)",
  milestoneFromLabel: "A partir da sequência",
  milestoneFromHint: 'A primeira sequência que ele paga. Vazio: igual ao "a cada".',
  milestoneIconHint: "Mostrado no menu de marcos: dê a ele o nome do bônus.",
  milestoneActionsHint: "Executadas com o resgate do dia que o alcança ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Remover este marco",
  milestoneNext: "Próximos a partir do dia 1: {{list}}"
}, Ye = {
  cycleLength: "Длина цикла",
  cycleHint: "Сколько дней до того, как награды снова начнутся с 1-го дня. Серия продолжается.",
  days: "Дней: {{count}}",
  legendTitle: "Обозначения",
  legendOwn: "Своя награда",
  legendDefault: "Награда остальных дней",
  defaultTitle: "Остальные дни",
  defaultHint: "Что даёт день без своей награды.",
  defaultNone: "Ничего: в эти дни награды нет.",
  defaultAdd: "Добавить награду для остальных дней",
  defaultRemove: "Без награды в остальные дни",
  day: "День {{day}}",
  ownHint: "Своя награда вместо награды остальных дней.",
  ownStackHint: "Своя награда в дополнение к награде остальных дней.",
  stackLabel: "С наградой остальных дней",
  stackFollow: "По умолчанию ({{mode}})",
  stackReplace: "Заменяет её",
  stackAdd: "Добавляется к ней",
  stackAllLabel: "День со своей наградой",
  stackAllHint: "Заменяет эту награду или выдаёт её тоже (сначала эту). Каждый день может решить иначе.",
  stackBadge: "Выдаёт и награду остальных дней",
  legendStack: "Выдаёт и награду остальных дней",
  inheritHint: "Этот день выдаёт награду остальных дней.",
  customize: "Дать этому дню свою награду",
  editDefault: "Изменить награду остальных дней",
  reset: "Вернуть награду остальных дней",
  icon: "Иконка",
  iconHint: "Показывается в меню календаря: назови её по награде.",
  actions: "Действия",
  actionsHint: "Выполняются, когда день забирают: give_item, give_money, команда… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "Шагов: {{count}}",
  noActions: "нет действий",
  outsideTitle: "Дни за пределами цикла",
  outsideHint: "Плагин отклоняет файл, пока эти дни в списке: удлини цикл или удали их.",
  remove: "Удалить день {{day}}",
  pickTitle: "Ничего не выбрано",
  pick: "Нажми на день, на «Остальные дни» или на рубеж: его награда откроется здесь.",
  milestonesTitle: "Рубежи серии",
  milestonesHint: "Бонусы сверх награды дня, когда серия их достигает. Перерыв начинает их заново.",
  milestonesNone: "Рубежей пока нет.",
  milestoneAddAt: "+ Один раз за серию",
  milestoneAddEvery: "+ Снова и снова",
  milestoneAt: "На {{at}}-й день",
  milestoneEvery: "Каждые {{every}} дн.",
  milestoneEveryFrom: "Каждые {{every}} дн., начиная с {{from}}",
  milestoneInvalid: "Нет ни at, ни every: плагин отклоняет файл",
  milestoneNoRepeat: "Ни один рубеж не повторяется: после последнего игроку выгоднее прервать серию, чем продолжать. Заверши рубежом «снова и снова».",
  milestoneKind: "Выдаётся",
  milestoneOnce: "Один раз за серию",
  milestoneRepeat: "Снова и снова",
  milestoneAtLabel: "При серии",
  milestoneEveryLabel: "Каждые (дней серии)",
  milestoneFromLabel: "Начиная с серии",
  milestoneFromHint: "Первая серия, на которой он выдаётся. Пусто: то же, что «каждые».",
  milestoneIconHint: "Показывается в меню рубежей: назови её по бонусу.",
  milestoneActionsHint: "Выполняются, когда забирают день, достигающий его ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Удалить этот рубеж",
  milestoneNext: "Следующие с 1-го дня: {{list}}"
}, Ze = {
  cycleLength: "Cycle length",
  cycleHint: "Days before the rewards start again at day 1. The streak goes on.",
  days: "{{count}} days",
  legendTitle: "Legend",
  legendOwn: "Its own reward",
  legendDefault: "Reward of the other days",
  defaultTitle: "The other days",
  defaultHint: "What a day without its own reward pays.",
  defaultNone: "None: no reward on those days.",
  defaultAdd: "Add a reward for the other days",
  defaultRemove: "No reward on the other days",
  day: "Day {{day}}",
  ownHint: "Its own reward, in place of the other days' one.",
  ownStackHint: "Its own reward, paid on top of the other days' one.",
  stackLabel: "With the reward of the other days",
  stackFollow: "Default ({{mode}})",
  stackReplace: "Replaces it",
  stackAdd: "Adds to it",
  stackAllLabel: "A day with its own reward",
  stackAllHint: "Replaces this reward, or pays it too (this one first). Each day can say otherwise.",
  stackBadge: "Also pays the reward of the other days",
  legendStack: "Also pays the other days' reward",
  inheritHint: "This day pays the reward of the other days.",
  customize: "Give this day its own reward",
  editDefault: "Edit the reward of the other days",
  reset: "Back to the reward of the other days",
  icon: "Icon",
  iconHint: "Shown in the calendar menu: name it after the reward.",
  actions: "Actions",
  actionsHint: "Run when the day is claimed: give_item, give_money, a command… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "{{count}} step(s)",
  noActions: "no action",
  outsideTitle: "Days past the cycle",
  outsideHint: "The plugin refuses the file while these days are listed: lengthen the cycle or remove them.",
  remove: "Remove day {{day}}",
  pickTitle: "Nothing selected",
  pick: 'Click a day, "The other days" or a milestone: its reward opens here.',
  milestonesTitle: "Streak milestones",
  milestonesHint: "Bonuses on top of the day's reward, when the streak reaches them. A break starts them again.",
  milestonesNone: "No milestone yet.",
  milestoneAddAt: "+ Once per streak",
  milestoneAddEvery: "+ Again and again",
  milestoneAt: "At {{at}} days",
  milestoneEvery: "Every {{every}} days",
  milestoneEveryFrom: "Every {{every}} days from {{from}}",
  milestoneInvalid: "Neither at nor every: the plugin refuses the file",
  milestoneNoRepeat: 'No milestone repeats: past the last one, a player earns more by breaking their streak than by going on. End with an "again and again" milestone.',
  milestoneKind: "Paid",
  milestoneOnce: "Once per streak",
  milestoneRepeat: "Again and again",
  milestoneAtLabel: "At streak",
  milestoneEveryLabel: "Every (days of streak)",
  milestoneFromLabel: "From streak",
  milestoneFromHint: "The first streak it pays. Empty: the same as every.",
  milestoneIconHint: "Shown in the milestones menu: name it after the bonus.",
  milestoneActionsHint: "Run with the claim of the day that reaches it ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Remove this milestone",
  milestoneNext: "Next ones from day 1: {{list}}"
}, Je = {
  cycleLength: "Longueur du cycle",
  cycleHint: "Jours avant que les récompenses reprennent au jour 1. Le streak continue.",
  days: "{{count}} jours",
  legendTitle: "Légende",
  legendOwn: "Récompense propre",
  legendDefault: "Récompense des autres jours",
  defaultTitle: "Les autres jours",
  defaultHint: "Ce que rapporte un jour sans récompense propre.",
  defaultNone: "Aucune : pas de récompense ces jours-là.",
  defaultAdd: "Ajouter une récompense pour les autres jours",
  defaultRemove: "Pas de récompense les autres jours",
  day: "Jour {{day}}",
  ownHint: "Sa propre récompense, à la place de celle des autres jours.",
  ownStackHint: "Sa propre récompense, en plus de celle des autres jours.",
  stackLabel: "Avec la récompense des autres jours",
  stackFollow: "Par défaut ({{mode}})",
  stackReplace: "La remplace",
  stackAdd: "S'y ajoute",
  stackAllLabel: "Un jour avec sa propre récompense",
  stackAllHint: "Remplace cette récompense, ou la donne aussi (celle-ci d'abord). Chaque jour peut faire autrement.",
  stackBadge: "Donne aussi la récompense des autres jours",
  legendStack: "Paie aussi la récompense des autres jours",
  inheritHint: "Ce jour rapporte la récompense des autres jours.",
  customize: "Donner à ce jour sa propre récompense",
  editDefault: "Modifier la récompense des autres jours",
  reset: "Revenir à la récompense des autres jours",
  icon: "Icône",
  iconHint: "Affichée dans le calendrier : nomme-la d'après la récompense.",
  actions: "Actions",
  actionsHint: "Exécutées quand le jour est réclamé : give_item, give_money, une commande… ({streak}, {cycle_day}, {cycle_length}).",
  steps: "{{count}} étape(s)",
  noActions: "aucune action",
  outsideTitle: "Jours hors du cycle",
  outsideHint: "Le plugin refuse le fichier tant que ces jours y sont : allonge le cycle ou retire-les.",
  remove: "Retirer le jour {{day}}",
  pickTitle: "Aucune sélection",
  pick: "Clique sur un jour, « Les autres jours » ou un palier : sa récompense s'ouvre ici.",
  milestonesTitle: "Paliers de streak",
  milestonesHint: "Des bonus en plus de la récompense du jour, quand le streak les atteint. Un streak cassé les fait recommencer.",
  milestonesNone: "Aucun palier pour l'instant.",
  milestoneAddAt: "+ Une fois par streak",
  milestoneAddEvery: "+ Répétable",
  milestoneAt: "À {{at}} jours",
  milestoneEvery: "Tous les {{every}} jours",
  milestoneEveryFrom: "Tous les {{every}} jours dès {{from}}",
  milestoneInvalid: "Ni at ni every : le plugin refuse le fichier",
  milestoneNoRepeat: "Aucun palier ne se répète : passé le dernier, un joueur gagne plus à casser son streak qu'à continuer. Termine par un palier répétable.",
  milestoneKind: "Payé",
  milestoneOnce: "Une fois par streak",
  milestoneRepeat: "Répétable",
  milestoneAtLabel: "Au streak",
  milestoneEveryLabel: "Tous les (jours de streak)",
  milestoneFromLabel: "À partir du streak",
  milestoneFromHint: "Le premier streak qui le paie. Vide : le même que every.",
  milestoneIconHint: "Affichée dans le menu des paliers : nomme-la d'après le bonus.",
  milestoneActionsHint: "Exécutées avec la réclamation du jour qui l'atteint ({streak}, {cycle_day}, {cycle_length}).",
  milestoneRemove: "Supprimer ce palier",
  milestoneNext: "Les prochains depuis le jour 1 : {{list}}"
}, w = se({ en: Ze, fr: Je, es: Ke, pt: Ve, de: $e, ru: Ye, pl: We });
function Ge({ projectId: e, value: t, set: a, readOnly: i }) {
  const n = w(), o = f(t) ?? {}, r = ge(o), l = he(o), y = f(o.default_day), [m, u] = me(null), c = V(e), g = (p) => c ? Y(c, p, ce(c)[0] ?? "en") : "", h = (p, v) => a(["days"], be(o, p, v)), b = G(o), k = (p) => a(["milestones"], p.length > 0 ? p : void 0), x = (p) => {
    k([...b, p]), u({ milestone: b.length });
  }, R = typeof m == "object" && m !== null ? m.milestone : -1;
  return /* @__PURE__ */ d("div", { className: "daily-rewards", children: [
    /* @__PURE__ */ d("div", { className: "daily-toolbar", children: [
      /* @__PURE__ */ d("label", { className: "daily-cycle", children: [
        /* @__PURE__ */ s("span", { className: "field-label", children: n("cycleLength") }),
        /* @__PURE__ */ s(
          "input",
          {
            className: "input daily-cycle-input",
            type: "number",
            min: 1,
            value: D(o),
            disabled: i,
            onChange: (p) => {
              const v = Number.parseInt(p.target.value, 10);
              Number.isInteger(v) && v >= 1 && a(["cycle_length"], v);
            }
          }
        ),
        /* @__PURE__ */ s("span", { className: "daily-faint", children: n("cycleHint") })
      ] }),
      /* @__PURE__ */ d("div", { className: "daily-legend", role: "note", "aria-label": n("legendTitle"), children: [
        /* @__PURE__ */ s("span", { className: "daily-legend-title", children: n("legendTitle") }),
        /* @__PURE__ */ d("span", { className: "daily-legend-item", children: [
          /* @__PURE__ */ s("span", { className: "daily-legend-swatch is-own", "aria-hidden": "true" }),
          n("legendOwn")
        ] }),
        /* @__PURE__ */ d("span", { className: "daily-legend-item", children: [
          /* @__PURE__ */ s("span", { className: "daily-legend-swatch is-default", "aria-hidden": "true" }),
          n("legendDefault")
        ] }),
        r.some((p) => p.stacks) && /* @__PURE__ */ d("span", { className: "daily-legend-item", children: [
          /* @__PURE__ */ s("span", { className: "daily-legend-swatch is-own", "aria-hidden": "true", children: /* @__PURE__ */ s("span", { className: "daily-legend-plus", children: "+" }) }),
          n("legendStack")
        ] })
      ] })
    ] }),
    l.length > 0 && /* @__PURE__ */ d("div", { className: "daily-outside", role: "alert", children: [
      /* @__PURE__ */ s("strong", { children: n("outsideTitle") }),
      /* @__PURE__ */ s("span", { children: n("outsideHint") }),
      /* @__PURE__ */ s("div", { className: "daily-outside-days", children: l.map((p) => /* @__PURE__ */ d(
        "button",
        {
          type: "button",
          className: "chip",
          disabled: i,
          onClick: () => h(p, void 0),
          children: [
            n("remove", { day: p }),
            " ×"
          ]
        },
        p
      )) })
    ] }),
    /* @__PURE__ */ d("div", { className: "daily-layout", children: [
      /* @__PURE__ */ d("div", { className: "daily-board", children: [
        /* @__PURE__ */ d(
          "button",
          {
            type: "button",
            className: `daily-default${m === "default" ? " is-selected" : ""}`,
            onClick: () => u("default"),
            children: [
              /* @__PURE__ */ s(E, { reward: y }),
              /* @__PURE__ */ d("span", { className: "daily-default-text", children: [
                /* @__PURE__ */ s("span", { className: "daily-default-title", children: n("defaultTitle") }),
                /* @__PURE__ */ s("span", { className: "daily-faint", children: n(y ? "defaultHint" : "defaultNone") })
              ] })
            ]
          }
        ),
        /* @__PURE__ */ s("div", { className: "daily-grid", style: { gridTemplateColumns: `repeat(${ye}, minmax(0, 1fr))` }, children: r.map((p) => /* @__PURE__ */ s(
          Xe,
          {
            cell: p,
            projectId: e,
            selected: m === p.day,
            onSelect: () => u(p.day)
          },
          p.day
        )) }),
        /* @__PURE__ */ s(
          tt,
          {
            rewards: o,
            entries: b,
            projectId: e,
            selected: R,
            readOnly: i,
            onSelect: (p) => u({ milestone: p }),
            onAdd: x
          }
        )
      ] }),
      /* @__PURE__ */ s("aside", { className: `daily-panel${m === null ? " is-empty" : ""}`, children: m === null ? /* @__PURE__ */ d("div", { className: "daily-panel-empty", children: [
        /* @__PURE__ */ s("span", { className: "daily-panel-empty-title", children: n("pickTitle") }),
        /* @__PURE__ */ s("span", { className: "daily-faint", children: n("pick") })
      ] }) : typeof m == "object" ? b[m.milestone] ? /* @__PURE__ */ s(
        nt,
        {
          projectId: e,
          entry: b[m.milestone],
          readOnly: i,
          onChange: (p) => k(b.map((v, ie) => ie === m.milestone ? p : v)),
          onRemove: () => {
            k(b.filter((p, v) => v !== m.milestone)), u(null);
          }
        }
      ) : /* @__PURE__ */ s("p", { className: "daily-faint", children: n("pick") }) : m === "default" ? /* @__PURE__ */ s(S, { title: n("defaultTitle"), hint: n(y ? "defaultHint" : "defaultNone"), children: y ? /* @__PURE__ */ d(Z, { children: [
        /* @__PURE__ */ s(
          U,
          {
            projectId: e,
            reward: y,
            readOnly: i,
            onChange: (p, v) => a(["default_day", ...p], v)
          }
        ),
        /* @__PURE__ */ s("div", { className: "daily-fields", children: /* @__PURE__ */ d("div", { children: [
          /* @__PURE__ */ s("div", { className: "field-label", children: n("stackAllLabel") }),
          /* @__PURE__ */ s("div", { className: "daily-faint", children: n("stackAllHint") }),
          /* @__PURE__ */ s("div", { className: "daily-milestone-kind", children: [!1, !0].map((p) => /* @__PURE__ */ s(
            "button",
            {
              type: "button",
              className: `chip${M(o) === p ? " is-active" : ""}`,
              disabled: i,
              onClick: () => a(["with_default_day"], p),
              children: n(p ? "stackAdd" : "stackReplace")
            },
            String(p)
          )) })
        ] }) }),
        /* @__PURE__ */ s(
          "button",
          {
            type: "button",
            className: "btn btn-ghost btn-sm",
            disabled: i,
            onClick: () => a(["default_day"], void 0),
            children: n("defaultRemove")
          }
        )
      ] }) : /* @__PURE__ */ s(
        "button",
        {
          type: "button",
          className: "btn btn-sm",
          disabled: i,
          onClick: () => a(["default_day"], { icon: { material: "BREAD" }, actions: [] }),
          children: n("defaultAdd")
        }
      ) }) : /* @__PURE__ */ s(
        et,
        {
          day: m,
          projectId: e,
          own: _(o).get(m),
          fallback: y,
          stacksAll: M(o),
          stacks: J(o, _(o).get(m) ?? {}),
          readOnly: i,
          onCustomize: () => h(m, Ae(y, g) ?? { icon: { material: "CHEST" }, actions: [] }),
          onReset: () => h(m, void 0),
          onChange: (p, v) => a(["days", Qe(o, m), ...p], v),
          onEditDefault: () => u("default")
        }
      ) })
    ] })
  ] });
}
function Qe(e, t) {
  return Object.keys(f(e.days) ?? {}).find((a) => Number(a) === t) ?? String(t);
}
function Xe({
  cell: e,
  projectId: t,
  selected: a,
  onSelect: i
}) {
  const n = w(), o = O(t, e.reward?.icon), r = ["daily-cell", e.own ? "is-own" : "is-default", a ? "is-selected" : ""];
  return /* @__PURE__ */ d("button", { type: "button", className: r.join(" "), onClick: i, title: n("day", { day: e.day }), children: [
    /* @__PURE__ */ s("span", { className: "daily-cell-day", children: e.day }),
    e.stacks && /* @__PURE__ */ s("span", { className: "daily-cell-stack", title: n("stackBadge"), "aria-label": n("stackBadge"), children: "+" }),
    /* @__PURE__ */ s(E, { reward: e.reward }),
    e.own && o && /* @__PURE__ */ s("span", { className: "daily-cell-title", children: /* @__PURE__ */ s(F, { source: o, maxLines: 2, align: "center", scale: 1 }) })
  ] });
}
function E({ reward: e }) {
  const t = e?.icon, a = ke(t), i = oe(a), n = we(t);
  return /* @__PURE__ */ d("span", { className: "daily-slot", children: [
    i ? /* @__PURE__ */ s("img", { src: i, alt: a, draggable: !1 }) : /* @__PURE__ */ s("span", { className: "daily-slot-name", children: a ? a.slice(0, 3) : "—" }),
    n > 1 && /* @__PURE__ */ s("span", { className: "daily-slot-count", children: n })
  ] });
}
function O(e, t) {
  const a = V(e), i = de();
  return Ne(t, i, (n) => a ? Y(a, n, i) : "");
}
function S({ title: e, hint: t, children: a }) {
  return /* @__PURE__ */ d("div", { className: "daily-panel-body", children: [
    /* @__PURE__ */ d("div", { children: [
      /* @__PURE__ */ s("div", { className: "daily-panel-title", children: e }),
      /* @__PURE__ */ s("div", { className: "daily-faint", children: t })
    ] }),
    a
  ] });
}
function et({
  day: e,
  projectId: t,
  own: a,
  fallback: i,
  stacksAll: n,
  stacks: o,
  readOnly: r,
  onCustomize: l,
  onReset: y,
  onChange: m,
  onEditDefault: u
}) {
  const c = w(), g = O(t, (a ?? i)?.icon);
  if (!a) {
    const h = xe(i);
    return /* @__PURE__ */ d(S, { title: c("day", { day: e }), hint: c("inheritHint"), children: [
      /* @__PURE__ */ d("div", { className: "daily-inherited", children: [
        /* @__PURE__ */ s(E, { reward: i }),
        /* @__PURE__ */ d("span", { className: "daily-inherited-text", children: [
          g ? /* @__PURE__ */ s(F, { source: g, scale: 1 }) : /* @__PURE__ */ s("span", { className: "daily-faint", children: c("defaultNone") }),
          /* @__PURE__ */ s("span", { className: "daily-faint", children: h > 0 ? c("steps", { count: h }) : c("noActions") })
        ] })
      ] }),
      /* @__PURE__ */ s("button", { type: "button", className: "btn btn-sm", disabled: r, onClick: l, children: c("customize") }),
      /* @__PURE__ */ s("button", { type: "button", className: "btn btn-ghost btn-sm", onClick: u, children: c("editDefault") })
    ] });
  }
  return /* @__PURE__ */ d(S, { title: c("day", { day: e }), hint: c(i && o ? "ownStackHint" : "ownHint"), children: [
    /* @__PURE__ */ s(U, { projectId: t, reward: a, readOnly: r, onChange: m }),
    i && /* @__PURE__ */ s("fieldset", { className: "daily-fields", disabled: r, children: /* @__PURE__ */ d("div", { children: [
      /* @__PURE__ */ s("div", { className: "field-label", children: c("stackLabel") }),
      /* @__PURE__ */ s("div", { className: "daily-milestone-kind", children: [void 0, !1, !0].map((h) => /* @__PURE__ */ s(
        "button",
        {
          type: "button",
          className: `chip${a.with_default_day === h ? " is-active" : ""}`,
          onClick: () => m(["with_default_day"], h),
          children: h === void 0 ? c("stackFollow", { mode: c(n ? "stackAdd" : "stackReplace") }) : c(h ? "stackAdd" : "stackReplace")
        },
        String(h)
      )) })
    ] }) }),
    /* @__PURE__ */ s("button", { type: "button", className: "btn btn-ghost btn-sm", disabled: r, onClick: y, children: c("reset") })
  ] });
}
function U({
  projectId: e,
  reward: t,
  readOnly: a,
  iconHint: i,
  actionsHint: n,
  onChange: o
}) {
  const r = w();
  return /* @__PURE__ */ d("fieldset", { className: "daily-fields", disabled: a, children: [
    /* @__PURE__ */ d("div", { children: [
      /* @__PURE__ */ s("div", { className: "field-label", children: r("icon") }),
      /* @__PURE__ */ s("div", { className: "daily-faint", children: i ?? r("iconHint") }),
      /* @__PURE__ */ s(le, { projectId: e, value: t.icon, onChange: (l) => o(["icon"], l) })
    ] }),
    /* @__PURE__ */ d("div", { children: [
      /* @__PURE__ */ s("div", { className: "field-label", children: r("actions") }),
      /* @__PURE__ */ s("div", { className: "daily-faint", children: n ?? r("actionsHint") }),
      /* @__PURE__ */ s(
        re,
        {
          projectId: e,
          value: Array.isArray(t.actions) ? t.actions : [],
          onChange: (l) => o(["actions"], l)
        }
      )
    ] })
  ] });
}
function tt({
  rewards: e,
  entries: t,
  projectId: a,
  selected: i,
  readOnly: n,
  onSelect: o,
  onAdd: r
}) {
  const l = w(), y = A(e), m = B(y, 1, 8).map((u) => u.streak);
  return /* @__PURE__ */ d("section", { className: "daily-milestones", children: [
    /* @__PURE__ */ d("div", { children: [
      /* @__PURE__ */ s("div", { className: "daily-panel-title", children: l("milestonesTitle") }),
      /* @__PURE__ */ s("div", { className: "daily-faint", children: l("milestonesHint") })
    ] }),
    _e(y) && /* @__PURE__ */ s("div", { className: "daily-outside", role: "alert", children: l("milestoneNoRepeat") }),
    t.length === 0 ? /* @__PURE__ */ s("span", { className: "daily-faint", children: l("milestonesNone") }) : /* @__PURE__ */ s("div", { className: "daily-milestone-list", children: t.map((u, c) => /* @__PURE__ */ s(
      at,
      {
        entry: u,
        projectId: a,
        selected: i === c,
        onSelect: () => o(c)
      },
      c
    )) }),
    m.length > 0 && /* @__PURE__ */ s("span", { className: "daily-faint", children: l("milestoneNext", { list: m.join(", ") }) }),
    /* @__PURE__ */ d("div", { className: "daily-milestone-add", children: [
      /* @__PURE__ */ s(
        "button",
        {
          type: "button",
          className: "btn btn-sm",
          disabled: n,
          onClick: () => r({ at: 30, icon: { material: "NETHER_STAR" }, actions: [] }),
          children: l("milestoneAddAt")
        }
      ),
      /* @__PURE__ */ s(
        "button",
        {
          type: "button",
          className: "btn btn-sm",
          disabled: n,
          onClick: () => r({ every: 50, icon: { material: "NETHER_STAR" }, actions: [] }),
          children: l("milestoneAddEvery")
        }
      )
    ] })
  ] });
}
function at({
  entry: e,
  projectId: t,
  selected: a,
  onSelect: i
}) {
  const n = w(), o = O(t, e.icon), r = q(e);
  return /* @__PURE__ */ d("button", { type: "button", className: ["daily-default", "daily-milestone", a ? "is-selected" : "", r ? "" : "is-invalid"].join(" "), onClick: i, children: [
    /* @__PURE__ */ s(E, { reward: e }),
    /* @__PURE__ */ d("span", { className: "daily-default-text", children: [
      /* @__PURE__ */ s("span", { className: "daily-default-title", children: r ? Q(r, n) : n("milestoneInvalid") }),
      o && /* @__PURE__ */ s(F, { source: o, maxLines: 1, scale: 1 })
    ] })
  ] });
}
function C(e) {
  const t = Number.parseInt(e, 10);
  return Number.isInteger(t) && t >= 1 ? t : void 0;
}
function nt({
  projectId: e,
  entry: t,
  readOnly: a,
  onChange: i,
  onRemove: n
}) {
  const o = w(), r = q(t), l = t.at === void 0 && t.every !== void 0, y = (u, c) => {
    const g = { ...t, [u]: c };
    c === void 0 && delete g[u];
    const { at: h, every: b, from: k, ...x } = g;
    return Object.fromEntries(
      Object.entries({ at: h, every: b, from: k, ...x }).filter(([, R]) => R !== void 0)
    );
  }, m = (u) => {
    if (u === l) return;
    const { at: c, every: g, from: h, ...b } = t, k = Number(c) || Number(g) || 30;
    i(u ? { every: k, ...b } : { at: k, ...b });
  };
  return /* @__PURE__ */ d(S, { title: r ? Q(r, o) : o("milestoneInvalid"), hint: o("milestonesHint"), children: [
    /* @__PURE__ */ d("fieldset", { className: "daily-fields", disabled: a, children: [
      /* @__PURE__ */ d("div", { children: [
        /* @__PURE__ */ s("div", { className: "field-label", children: o("milestoneKind") }),
        /* @__PURE__ */ d("div", { className: "daily-milestone-kind", children: [
          /* @__PURE__ */ s("button", { type: "button", className: `chip${l ? "" : " is-active"}`, onClick: () => m(!1), children: o("milestoneOnce") }),
          /* @__PURE__ */ s("button", { type: "button", className: `chip${l ? " is-active" : ""}`, onClick: () => m(!0), children: o("milestoneRepeat") })
        ] })
      ] }),
      l ? /* @__PURE__ */ d(Z, { children: [
        /* @__PURE__ */ d("label", { children: [
          /* @__PURE__ */ s("span", { className: "field-label", children: o("milestoneEveryLabel") }),
          /* @__PURE__ */ s(
            "input",
            {
              className: "input",
              type: "number",
              min: 1,
              value: String(t.every ?? ""),
              onChange: (u) => i(y("every", C(u.target.value)))
            }
          )
        ] }),
        /* @__PURE__ */ d("label", { children: [
          /* @__PURE__ */ s("span", { className: "field-label", children: o("milestoneFromLabel") }),
          /* @__PURE__ */ s("span", { className: "daily-faint", children: o("milestoneFromHint") }),
          /* @__PURE__ */ s(
            "input",
            {
              className: "input",
              type: "number",
              min: 1,
              value: String(t.from ?? ""),
              placeholder: String(t.every ?? ""),
              onChange: (u) => i(y("from", C(u.target.value)))
            }
          )
        ] })
      ] }) : /* @__PURE__ */ d("label", { children: [
        /* @__PURE__ */ s("span", { className: "field-label", children: o("milestoneAtLabel") }),
        /* @__PURE__ */ s(
          "input",
          {
            className: "input",
            type: "number",
            min: 1,
            value: String(t.at ?? ""),
            onChange: (u) => i(y("at", C(u.target.value)))
          }
        )
      ] })
    ] }),
    /* @__PURE__ */ s(
      U,
      {
        projectId: e,
        reward: t,
        readOnly: a,
        iconHint: o("milestoneIconHint"),
        actionsHint: o("milestoneActionsHint"),
        onChange: (u, c) => i(y(u[0], c))
      }
    ),
    /* @__PURE__ */ s("button", { type: "button", className: "btn btn-ghost btn-sm", disabled: a, onClick: n, children: o("milestoneRemove") })
  ] });
}
const it = `
.daily-rewards { display: flex; flex-direction: column; gap: 16px; }
.daily-toolbar { display: flex; flex-wrap: wrap; align-items: flex-end; justify-content: space-between; gap: 12px; }
.daily-cycle { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; }
.daily-cycle-input { width: 80px; }
.daily-faint { color: var(--text-faint); font-size: 12px; line-height: 1.4; }
.daily-legend { display: flex; flex-wrap: wrap; align-items: center; gap: 6px 14px; padding: 6px 10px;
  border-radius: var(--r-md); border: 1px dashed var(--border-soft); font-size: 12px; color: var(--text-faint);
  cursor: default; user-select: none; }
.daily-legend-title { font-size: 10px; font-weight: 600; letter-spacing: 0.08em; text-transform: uppercase;
  color: var(--text-faint); }
.daily-legend-item { display: inline-flex; align-items: center; gap: 6px; }
.daily-legend-swatch { position: relative; flex: none; display: inline-flex; align-items: center; justify-content: center;
  width: 18px; height: 22px; border-radius: 4px; border: 1px solid var(--border-soft); background: var(--surface-inset); }
.daily-legend-swatch::after { content: ""; width: 8px; height: 8px; margin-top: 4px; border-radius: 1px; background: var(--mc-slot-bg); }
.daily-legend-swatch.is-default::after { opacity: 0.45; }
.daily-legend-swatch.is-own { border: 2px solid var(--fam-reward); background: var(--fam-reward-soft); }
.daily-legend-plus { position: absolute; top: -1px; right: 1px; font-size: 9px; font-weight: 700; line-height: 1;
  color: var(--fam-reward); }
.daily-outside { display: flex; flex-direction: column; gap: 6px; padding: 10px 12px; border-radius: var(--r-md);
  background: var(--warning-soft); border: 1px solid var(--warning); color: var(--text); font-size: 13px; }
.daily-outside-days { display: flex; flex-wrap: wrap; gap: 6px; }
.daily-layout { display: grid; grid-template-columns: minmax(0, 1fr) minmax(280px, 380px); gap: 16px; align-items: start; }
@media (max-width: 900px) { .daily-layout { grid-template-columns: minmax(0, 1fr); } }
.daily-board { display: flex; flex-direction: column; gap: 12px; min-width: 0; }
.daily-default { display: flex; align-items: center; gap: 12px; padding: 10px 12px; text-align: left; cursor: pointer;
  border-radius: var(--r-md); border: 1px dashed var(--border); background: var(--surface); color: var(--text); }
.daily-default:hover { border-color: var(--brand-line); }
.daily-default-text { display: flex; flex-direction: column; gap: 2px; }
.daily-default-title { font-weight: 600; font-size: 13px; }
.daily-grid { display: grid; gap: 6px; }
.daily-cell { position: relative; display: flex; flex-direction: column; align-items: center; justify-content: flex-start;
  gap: 4px; min-height: 92px; padding: 18px 4px 6px; cursor: pointer; overflow: hidden;
  border-radius: var(--r-md); border: 1px solid var(--border-soft); background: var(--surface-inset); color: var(--text); }
.daily-cell:hover { border-color: var(--brand-line); }
.daily-cell.is-default .daily-slot { opacity: 0.45; filter: grayscale(0.6); }
.daily-cell.is-own { border: 2px solid var(--fam-reward); background: var(--fam-reward-soft); }
.daily-cell.is-selected, .daily-default.is-selected { outline: 2px solid var(--brand); outline-offset: 1px; }
.daily-cell-day { position: absolute; top: 4px; left: 6px; font-size: 11px; font-weight: 600; color: var(--text-mut); }
.daily-cell.is-own .daily-cell-day { color: var(--text); }
.daily-cell-stack { position: absolute; top: 3px; right: 6px; font-size: 12px; font-weight: 700; line-height: 1;
  color: var(--fam-reward); }
.daily-cell-title { max-width: 100%; font-size: 10px; text-align: center; }
.daily-slot { position: relative; display: inline-flex; align-items: center; justify-content: center; flex: none;
  width: 40px; height: 40px; border-radius: var(--r-xs); background: var(--mc-slot-bg);
  box-shadow: inset 2px 2px 0 var(--mc-slot-dark), inset -2px -2px 0 var(--mc-slot-light); }
.daily-slot img { width: 32px; height: 32px; object-fit: contain; image-rendering: pixelated; }
.daily-slot-name { font-size: 10px; color: var(--text-faint); }
.daily-slot-count { position: absolute; right: 2px; bottom: 0; font-size: 12px; font-weight: 700; color: var(--text);
  text-shadow: 1px 1px 0 var(--background); }
.daily-panel { position: sticky; top: 0; padding: 14px; border-radius: var(--r-lg); border: 1px solid var(--border-soft);
  background: var(--surface); }
.daily-panel.is-empty { display: flex; align-items: center; justify-content: center; min-height: 320px;
  border-style: dashed; background: transparent; }
.daily-panel-empty { display: flex; flex-direction: column; gap: 6px; max-width: 260px; text-align: center; }
.daily-panel-empty-title { font-weight: 600; font-size: 13px; color: var(--text-mut); }
.daily-panel-body { display: flex; flex-direction: column; gap: 14px; align-items: stretch; }
.daily-panel-title { font-weight: 600; font-size: 15px; }
.daily-fields { display: flex; flex-direction: column; gap: 14px; border: 0; padding: 0; margin: 0; min-width: 0; }
.daily-fields > div { display: flex; flex-direction: column; gap: 6px; }
.daily-inherited { display: flex; align-items: center; gap: 10px; padding: 10px; border-radius: var(--r-md);
  background: var(--surface-inset); }
.daily-inherited-text { display: flex; flex-direction: column; gap: 4px; min-width: 0; }
.daily-milestones { display: flex; flex-direction: column; gap: 10px; padding-top: 12px; border-top: 1px solid var(--border-soft); }
.daily-milestone-list { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 8px; }
.daily-milestone { border-style: solid; }
.daily-milestone.is-invalid { border-color: var(--warning); }
.daily-milestone-add { display: flex; flex-wrap: wrap; gap: 8px; }
.daily-milestone-kind { display: flex; flex-wrap: wrap; gap: 6px; }
.daily-fields label { display: flex; flex-direction: column; gap: 6px; }
`;
ue("daily", it);
const st = {
  id: "daily",
  displayName: "Daily rewards",
  schemaVersion: "daily/v1",
  sidebar: { icon: () => null, label: "Daily rewards", to: "/m/daily" },
  routes: [],
  screens: { rewards: Ge },
  // The calendar menu previewed in the editor: its days, from the rewards draft.
  localPreviewRows: Pe
}, dt = { ...st, sdk: "1.20.0" };
export {
  dt as default
};
