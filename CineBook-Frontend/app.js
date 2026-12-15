const HOLD = 120; // seconds, keep equal to your backend hold time
const L = {
  theater: () =>
    TH.map((t) => [
      t.id,
      `#${t.id} ${t.name} · ${t.city} · ${t.address || ""}`,
    ]),
  movie: () =>
    MV.map((m) => [
      m.id,
      `#${m.id} ${m.title} · ${m.language} · ${m.duration}h`,
    ]),
  show: () =>
    SH.map((s) => [
      s.id,
      `#${s.id} ${s.title} · ${s.date} ${s.time} · Screen ${s.screenno} · ₹${s.price} · ${s.th.name}`,
    ]),
};
// Backend addresses. Change these if your services run on other ports.
const API = { c: "https://bookmyshowclone-cinebook-5.onrender.com", t: "https://bookmyshowclone-cinebook-3.onrender.com" };
const U = (u) => API[u[1]] + u.slice(2);
const enc = encodeURIComponent;
let TH = [],
  MV = [],
  SH = [],
  ready = false,
  cur;
const $ = (id) => document.getElementById(id);
const esc = (v) =>
  String(v ?? "").replace(/[&<>"']/g, (c) => "&#" + c.charCodeAt(0) + ";");
let me = JSON.parse(localStorage.getItem("guest") || "null"),
  picked = new Set(),
  timer,
  mt;
function say(t) {
  $("msg").textContent = t;
  $("msg").hidden = false;
  clearTimeout(mt);
  mt = setTimeout(() => ($("msg").hidden = true), 5000);
}
async function api(method, url, body) {
  const h = { "Content-Type": "application/json" };
  const r = await fetch(U(url), {
    method,
    headers: h,
    body: body && JSON.stringify(body),
  });
  const text = await r.text();
  let j;
  try {
    j = JSON.parse(text);
  } catch {
    const m = r.ok && text.match(/"message":"([^"]*)"/);
    j = m ? { message: m[1] } : text;
  }
  if (!r.ok) {
    const e =
      j?.message ||
      j?.error ||
      (r.status == 403
        ? "Request refused. Remove Spring Security from the service."
        : "Request failed (" + r.status + ")");
    say(e + " | " + method + " " + url.split("?")[0]);
    throw e;
  }
  return j && j.statuscode !== undefined ? j.data : j;
}
function show(el, d) {
  const flat = (o) =>
    Object.keys(o).filter(
      (k) => k !== "password" && (o[k] === null || typeof o[k] !== "object"),
    );
  if (d === null || typeof d !== "object") el.textContent = d || "Done";
  else {
    const a = [].concat(d);
    if (!a.length) {
      el.textContent = "Nothing found.";
      return;
    }
    if (typeof a[0] !== "object") {
      el.textContent = a.join(", ");
      return;
    }
    const k = flat(a[0]);
    el.innerHTML =
      '<div class="scroll"><table><tr>' +
      k.map((x) => "<th>" + esc(x)).join("") +
      "</tr>" +
      a
        .map(
          (o) => "<tr>" + k.map((x) => "<td>" + esc(o[x])).join("") + "</tr>",
        )
        .join("") +
      "</table></div>";
  }
}
// spec: "?name" = query param, "name" = JSON body, "seats[]" = JSON array body; ":type" sets input type
function form(box, label, method, url, spec, done) {
  const f = document.createElement("form"),
    fs = spec ? spec.split(" ") : [];
  f.innerHTML =
    fs
      .map((s, i) => {
        const [n, t = "text"] = s.replace("?", "").split(":");
        return `<label>${n.replace("[]", " (A1,A2)")}<input name="f${i}" type="${t}" ${t == "number" ? 'step="any"' : ""} ${n == "posterUrl" ? "" : "required"}></label>`;
      })
      .join("") + `<button>${label}</button>`;
  fs.forEach((s, i) => {
    const t = s.split(":")[1];
    if (L[t]) {
      const x = document.createElement("select");
      x.name = "f" + i;
      x.dataset.k = t;
      x.required = true;
      f.querySelector("[name=f" + i + "]").replaceWith(x);
    }
  });
  f.onsubmit = async (e) => {
    e.preventDefault();
    const q = new URLSearchParams();
    let body;
    fs.forEach((s, i) => {
      const [raw, t] = s.split(":"),
        n = raw.replace("?", ""),
        v = f.querySelector("[name=f" + i + "]").value.trim(),
        val = t == "number" || L[t] ? +v : v;
      if (raw[0] == "?") q.set(n, v);
      else if (n.endsWith("[]"))
        body = v.split(",").map((x) => x.trim().toUpperCase());
      else (body ??= {})[n] = val;
    });
    try {
      await done(
        await api(method, url + ("" + q ? "?" + q : ""), body),
        body,
        q,
      );
    } catch (e) {
      if (e instanceof Error) say(e.message);
    }
  };
  box.append(f);
}
function tab(t) {
  $("cust").hidden = t;
  $("thea").hidden = !t;
  $("tt").className = t ? "on" : "alt";
  $("tc").className = t ? "alt" : "on";
}
$("tc").onclick = () => tab(false);
$("tt").onclick = $("asAdmin").onclick = () => {
  tab(true);
  refresh();
};
$("wf").onsubmit = (e) => {
  e.preventDefault();
  customer();
};
if (me?.name) {
  $("cn").value = me.name;
  $("ce").value = me.email || "";
}
const norm = (s) =>
  String(s || "")
    .trim()
    .toLowerCase();
async function byEmail(email) {
  const r = await fetch(U("/c/customer/findByEmail?email=" + enc(email))).catch(
    () => null,
  );
  if (!r) throw new Error("Could not reach the customer service.");
  if (r.ok) {
    const j = await r.json();
    return j && j.statuscode !== undefined ? j.data : j;
  }
  if (!/No static resource/.test(await r.text())) return null;
  const all = await Promise.all(
    Array.from({ length: 150 }, (_, i) =>
      quiet("/c/customer/find?id=" + (i + 1)),
    ),
  );
  return all.find((c) => c && norm(c.email) == norm(email)) || null;
}
async function customer() {
  try {
    const c = await byEmail($("ce").value);
    if (!c) return say("No customer with this email. Please register first.");
    if (norm(c.name) != norm($("cn").value))
      return say("This email is registered under a different name.");
    me = { customerId: c.id, name: c.name, email: c.email };
    localStorage.setItem("guest", JSON.stringify(me));
    ready = true;
    $("auth").hidden = true;
    $("app").hidden = false;
    $("who").innerHTML =
      esc(c.name) + " (#" + c.id + ') <button class="alt">Log out</button>';
    $("who").lastChild.onclick = () => {
      localStorage.removeItem("guest");
      location.reload();
    };
    movies();
  } catch (e) {
    say(e.message || "Login failed.");
  }
}
$("rf").onsubmit = async (e) => {
  e.preventDefault();
  const f = e.target.elements,
    v = (n) => f[n].value.trim();
  try {
    await api("POST", "/c/create/customer", {
      name: v("name"),
      email: v("email"),
      phone: +v("phone"),
      age: +v("age"),
      gender: v("gender"),
    });
    $("cn").value = v("name");
    $("ce").value = v("email");
    say("Registered. Logging you in...");
    customer();
  } catch { }
};
async function movies() {
  try {
    const list = await api("GET", "/t/admin/movie/all");
    $("movies").textContent = list.length
      ? ""
      : "No movies yet. Add one in the Theater section.";
    list.forEach((m) => {
      const b = document.createElement("button");
      b.className = "movie";
      if (m.posterUrl) {
        const i = new Image();
        i.src = m.posterUrl;
        i.alt = "";
        i.referrerPolicy = "no-referrer";
        i.onerror = () => i.remove();
        b.append(i);
      }
      b.insertAdjacentHTML(
        "beforeend",
        `<b>${esc(m.title)}</b><small>${esc(m.language)}, ${esc(m.duration)} hrs</small>`,
      );
      b.onclick = () => pickMovie(m);
      $("movies").append(b);
    });
  } catch {
    $("movies").textContent = "Movies could not load.";
  }
}
function pickMovie(m) {
  cur = m;
  $("finder").hidden = false;
  $("mt").textContent = m.title + " (" + m.language + ")";
  const d = $("dates");
  d.innerHTML = "";
  for (let i = 0; i < 7; i++) {
    const dt = new Date(Date.now() + i * 864e5),
      b = document.createElement("button");
    b.className = "alt";
    b.textContent = dt.toLocaleDateString("en-GB", {
      weekday: "short",
      day: "numeric",
      month: "short",
    });
    b.onclick = () => {
      [...d.children].forEach((x) => (x.className = "alt"));
      b.className = "on";
      loadShows(dt.toLocaleDateString("en-CA"));
    };
    d.append(b);
  }
  d.firstChild.click();
  $("finder").scrollIntoView();
}
async function loadShows(date) {
  const box = $("shows");
  box.textContent = "Loading shows...";
  const list = await quiet(
    `/t/cinebook/shows/search?movieName=${enc(cur.title)}&language=${enc(cur.language)}&date=${date}`,
  );
  if (!list)
    return (box.textContent =
      "Could not load shows. Add CineBookController to the theater service and restart it.");
  box.innerHTML = "";
  const by = {};
  list
    .filter((s) => s.status != "INACTIVE")
    .forEach((s) => (by[s.theaterId] ??= []).push(s));
  const ids = Object.keys(by);
  if (!ids.length)
    return (box.textContent =
      "No shows for " + cur.title + " on " + date + ".");
  ids.forEach((id) => {
    const l = by[id],
      row = document.createElement("div");
    row.className = "row";
    row.innerHTML = `<b>#${id} ${esc(l[0].theaterName)}, ${esc(l[0].city)}</b>`;
    l.sort((a, b) => (a.time < b.time ? -1 : 1)).forEach((s) => {
      const b = document.createElement("button");
      b.className = "alt";
      b.textContent = `#${s.id} · ${s.title} · ${s.date} · ${s.time} · Screen ${s.screenno} · ₹${s.price}`;
      b.onclick = () => seats(s.id).catch(() => { });
      row.append(b);
    });
    box.append(row);
  });
}
async function seats(id) {
  const [show_, all, free] = await Promise.all([
    api("GET", "/t/theater/findShow?showId=" + id),
    api("GET", "/t/theater/show/seatLayout?showId=" + id),
    api("GET", "/c/customer/shows/seats/available?showId=" + id),
  ]);
  const open = new Set(free.map((s) => s.seatno));
  picked = new Set();
  clearInterval(timer);
  const box = $("book");
  box.hidden = false;
  box.innerHTML = `<h2>${esc(show_.title)}</h2><p>${esc(show_.date)} at ${esc(show_.time)}, screen ${esc(show_.screenno)}, ₹${esc(show_.price)} a seat</p><div class="screen">Screen this way</div><div class="scroll"><div class="seats"></div></div><p class="legend"><span></span>Available <span class="on"></span>Selected <span class="off"></span>Taken</p><div class="row"><button id="hold" disabled>Hold seats</button></div>`;
  const grid = box.querySelector(".seats");
  let cat;
  all
    .sort((a, b) => a.id - b.id)
    .forEach((s) => {
      if (s.category != cat) {
        cat = s.category;
        grid.insertAdjacentHTML("beforeend", `<b>${esc(cat)}</b>`);
      }
      const b = document.createElement("button");
      b.className = "alt";
      b.textContent = s.seatno;
      b.disabled = !open.has(s.seatno);
      b.onclick = () => {
        picked.has(s.seatno) ? picked.delete(s.seatno) : picked.add(s.seatno);
        b.className = picked.has(s.seatno) ? "on" : "alt";
        $("hold").disabled = !picked.size;
        $("hold").textContent = picked.size
          ? `Hold ${[...picked].join(", ")} for ₹${picked.size * show_.price}`
          : "Hold seats";
      };
      grid.append(b);
    });
  $("hold").onclick = async () => {
    try {
      review(
        id,
        await api("POST", "/c/customer/bookseat", {
          customerId: me.customerId,
          showId: +id,
          seat: [...picked],
        }),
      );
    } catch { }
  };
  box.scrollIntoView();
}
function review(id, t) {
  let left = HOLD;
  const box = $("book");
  box.innerHTML = `<div class="ticket"><h2>${esc(t.moviename)}</h2><p>${esc(t.date)} at ${esc(t.time)}, screen ${esc(t.screenNo)}<br>Seats ${esc(t.seatno)}<br><b>Total ₹${esc(t.totalPrice)}</b></p></div><div class="row"><button id="pay"></button><button id="drop" class="alt">Release seats</button></div>`;
  const tick = () => {
    if (left <= 0) {
      clearInterval(timer);
      say("Time is up and your seats were released.");
      seats(id).catch(() => { });
      return;
    }
    $("pay").textContent = `Pay now (${left--}s)`;
  };
  tick();
  timer = setInterval(tick, 1000);
  $("pay").onclick = async () => {
    $("pay").disabled = true;
    try {
      const k = await api(
        "PUT",
        "/c/customer/confirmticket/pay?custid=" + me.customerId,
      );
      clearInterval(timer);
      box.innerHTML = `<div class="ticket"><h2>Booked: ticket #${esc(k.id)}</h2><p>Booked by ${esc(me.name)}<br>${esc(k.moviename)}, seats ${esc(k.seatno)}<br>${esc(k.date)} at ${esc(k.showtime)}<br>Paid ₹${esc(k.totalamount)}</p></div>`;
      $("hist").click();
    } catch {
      if ($("pay")) $("pay").disabled = false;
    }
  };
  $("drop").onclick = async () => {
    clearInterval(timer);
    try {
      await api(
        "DELETE",
        "/c/customer/cancelSeatSelection?custId=" + me.customerId,
      );
      await seats(id);
    } catch { }
  };
}
$("hist").onclick = () =>
  api("GET", "/c/customer/ticketpurchase/history?custId=" + me?.customerId)
    .then((d) => show($("tickets"), d))
    .catch(() => { });
const run = (box, out) => (a) =>
  form($(box), a[0], a[1], a[2], a[3], (d) => show($(out), d));
[
  ["Ticket details", "GET", "/c/customer/ticketpurchase/find"],
  ["Ticket status", "GET", "/c/customer/ticketpurchase/status"],
  ["Cancel ticket", "DELETE", "/c/customer/ticket/cancel"],
  ["Cancellation details", "GET", "/c/customer/ticket/cancellation/details"],
  ["Refund status", "GET", "/c/customer/ticket/refund/status"],
].forEach((a) => run("tops", "tout")([...a, "?ticketId:number"]));
[
  [
    "Create customer profile",
    "POST",
    "/c/create/customer",
    "name email:email phone:number age:number gender",
  ],
  ["Find customer", "GET", "/c/customer/find", "?id:number"],
  ["Delete customer", "DELETE", "/c/customer/delete", "?id:number"],
  ["Theaters for movie", "GET", "/c/customer/findmovie", "?movieName"],
  ["Movie details", "GET", "/t/customer/findMovie", "?movieName"],
].forEach(run("acct", "aout"));
const quiet = async (u) => {
  try {
    const r = await fetch(U(u));
    if (!r.ok) return null;
    const j = await r.json();
    return j && j.statuscode !== undefined ? j.data : j;
  } catch {
    return null;
  }
};
function fill() {
  document.querySelectorAll("select[data-k]").forEach((s) => {
    const v = s.value;
    s.innerHTML =
      L[s.dataset.k]()
        .map(([i, l]) => `<option value="${i}">${esc(l)}</option>`)
        .join("") || '<option value="">(none yet)</option>';
    s.value = v;
  });
}
async function refresh() {
  const t = await quiet("/t/cinebook/theaters"),
    s = await quiet("/t/cinebook/shows");
  TH = t || [];
  SH = (s || []).map((x) => ({
    ...x,
    th: { id: x.theaterId, name: x.theaterName },
  }));
  MV = (await quiet("/t/admin/movie/all")) || [];
  fill();
  $("ov").innerHTML =
    (t && s
      ? ""
      : "<p><b>Theaters and shows could not load.</b> Add CineBookController.java to the theater service and restart it.</p>") +
    '<h3>Theaters</h3><div id="o1"></div><h3>Movies</h3><div id="o2"></div><h3>Shows</h3><div id="o3"></div>';
  show($("o1"), TH);
  show($("o2"), MV);
  show(
    $("o3"),
    SH.map(({ th, ...r }) => r),
  );
  if (window.mkInfo) mkInfo();
}
const S = "?showId:show",
  T = "?theaterid:theater";
const G = {
  Theaters: [
    [
      "Create theater",
      "POST",
      "/t/create/theater",
      "name description city phone:number mail:email address totalscreens:number status",
    ],
    ["Find theater", "GET", "/t/theater/find", "?id:theater"],
    [
      "Update theater",
      "PATCH",
      "/t/theater/updateAccount",
      T +
      " name description city phone:number mail:email totalScreens:number status",
    ],
    ["Delete theater", "DELETE", "/t/delete/theater", "?id:theater"],
  ],
  Movies: [
    [
      "Add movie",
      "POST",
      "/t/admin/create/movie",
      "title description casts duration:number language posterUrl:url",
    ],
    ["Find movie", "GET", "/t/admin/movie/find", "?id:movie"],
    ["Search movies", "GET", "/t/admin/movie/search", "?movieName"],
    [
      "Update movie",
      "PUT",
      "/t/admin/movie/update",
      "id:movie title description posterUrl:url",
    ],
    ["Delete movie", "DELETE", "/t/admin/movie/delete", "?id:movie"],
  ],
  Shows: [
    [
      "Shows of a theater",
      "GET",
      "/t/theater/findAllPlayingShows",
      "?theaterId:theater",
    ],
    ["Find show", "GET", "/t/theater/findShow", S],
    [
      "Update show",
      "PUT",
      "/t/theater/updateShow",
      "id:show date:date time:time screenno:number",
    ],
    ["Set status", "PATCH", "/t/theater/show/updateStatus", S + " ?status"],
    ["Delete show", "DELETE", "/t/theater/show/delete", T + " ?showid:show"],
    ["By date", "GET", "/t/theater/show/findByDate", T + " ?date:date"],
    ["By movie", "GET", "/t/theater/show/findByMovie", T + " ?movieName"],
    [
      "By screen",
      "GET",
      "/t/theater/show/findByScreen",
      T + " ?screenno:number",
    ],
    [
      "Show details",
      "GET",
      "/t/theater/show/getShowDetails",
      T + " ?showid:show",
    ],
  ],
  Seats: [
    ["Seat layout", "GET", "/t/theater/show/seatLayout", S],
    ["Seat status", "GET", "/t/theater/show/seatStatus", S],
    ["Available", "GET", "/t/shows/seats/available", S],
    ["Booked", "GET", "/t/theater/show/bookedSeats", S],
    ["Locked", "GET", "/t/theater/show/lockedSeats", S],
    ["Occupancy", "GET", "/t/theater/show/occupancy", S],
    ["Lock seats", "POST", "/t/shows/seats/lock", S + " seats[]"],
    ["Book seats", "POST", "/t/theater/show/bookSeats", S + " seats[]"],
    ["Release booked seats", "PUT", "/t/shows/seats/cancel", S + " seats[]"],
  ],
};
for (const [name, list] of Object.entries(G)) {
  const d = document.createElement("details");
  d.innerHTML = `<summary>${name}</summary><div id="g${name[0] + name.length}"></div>`;
  $("ops").append(d);
  list.forEach((a) =>
    form(d.lastChild, a[0], a[1], a[2], a[3], (r) => {
      show($("out"), r);
      $("res").scrollIntoView();
      if (a[1] != "GET") refresh();
    }),
  );
}

const mk = document.createElement("form"),
  info = document.createElement("div");
mk.innerHTML =
  '<label>Theater<select data-k="theater" name="th" required></select></label><label>Movie<select data-k="movie" name="mv" required></select></label><label>Date<input type="date" name="d" required></label><label>Time<input type="time" name="t" required></label><label>Screen<input type="number" name="sc" min="1" value="1" required></label><label>Seats (multiple of 30)<input type="number" name="cap" min="30" step="30" value="90" required></label><label>Price (₹)<input type="number" name="pr" min="0" required></label><label>Language<input name="lg" required></label><label>Duration (hrs)<input type="number" step="any" name="du" required></label><label>Description<input name="ds"></label><button>Create show</button>';
function fillMovie() {
  const m = MV.find((x) => x.id == mk.elements.mv.value);
  if (m) {
    mk.elements.lg.value = m.language || "";
    mk.elements.du.value = m.duration || "";
    mk.elements.ds.value = m.description || "";
  }
}
window.mkInfo = () => {
  const t = TH.find((x) => x.id == mk.elements.th.value),
    m = MV.find((x) => x.id == mk.elements.mv.value);
  if (t) mk.elements.sc.max = t.totalscreens;
  if (m && !mk.elements.lg.value) fillMovie();
  info.innerHTML =
    (t
      ? `<div class="info"><b>Theater #${t.id} ${esc(t.name)}</b><br>${esc(t.city)}, ${esc(t.address)} · ${esc(t.totalscreens)} screens · ${esc(t.status)}</div>`
      : "") +
    (m
      ? `<div class="info"><b>Movie #${m.id} ${esc(m.title)}</b><br>${esc(m.language)} · ${esc(m.duration)} hrs · ${esc(m.casts)}</div>`
      : "") +
    '<h3>Existing shows in this theater</h3><div id="ex"></div>';
  show(
    $("ex"),
    SH.filter((s) => t && s.theaterId == t.id).map((s) => ({
      id: s.id,
      movie: s.title,
      date: s.date,
      time: s.time,
      screen: s.screenno,
      seats: s.capacity,
      price: s.price,
      status: s.status,
    })),
  );
};
mk.elements.mv.onchange = () => {
  fillMovie();
  mkInfo();
};
mk.elements.th.onchange = mkInfo;
mk.onsubmit = async (e) => {
  e.preventDefault();
  const m = MV.find((x) => x.id == mk.elements.mv.value);
  if (!m || !mk.elements.th.value)
    return say("Add a movie and a theater first.");
  try {
    await api(
      "POST",
      "/t/theater/createNewShow?theaterId=" + mk.elements.th.value,
      {
        id: null,
        movie_id: +m.id,
        theaterId: +mk.elements.th.value,
        theatreName:
          (TH.find((x) => x.id == mk.elements.th.value) || {}).name || "",
        title: m.title,
        description: mk.elements.ds.value,
        language: mk.elements.lg.value,
        duration: +mk.elements.du.value,
        date: mk.elements.d.value,
        time: mk.elements.t.value,
        screenno: +mk.elements.sc.value,
        capacity: +mk.elements.cap.value,
        price: +mk.elements.pr.value,
      },
    );
    say("Show created.");
    refresh();
  } catch { }
};
$("mk").append(mk, info);
