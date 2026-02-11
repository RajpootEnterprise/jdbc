let currentOp = "create";

/* ---------- UTILITIES ---------- */
function showError(msg) {
  const box = document.getElementById("errorBox");
  box.innerText = msg;
  box.classList.remove("d-none");
}

function clearError() {
  document.getElementById("errorBox").classList.add("d-none");
}

function isValidEmail(e) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(e);
}

/* ---------- MAIN OP TOGGLE ---------- */
function showOp(op, btn) {
  clearError();

  document.querySelectorAll(".op").forEach(d => d.classList.add("d-none"));
  document.getElementById(op).classList.remove("d-none");

  document.querySelectorAll(".nav-link").forEach(b => b.classList.remove("active"));
  btn.classList.add("active");

  document.getElementById("modeSelect").value = "single";
  currentOp = op;
  toggleMode();
}

/* ---------- SINGLE / BULK TOGGLE ---------- */
function toggleMode() {
  clearError();
  const mode = document.getElementById("modeSelect").value;

  document.querySelectorAll(`#${currentOp} .single`)
    .forEach(d => d.classList.add("d-none"));
  document.querySelectorAll(`#${currentOp} .bulk`)
    .forEach(d => d.classList.add("d-none"));

  document.querySelector(`#${currentOp} .${mode}`).classList.remove("d-none");

  // 🔥 auto-load delete table
  if (currentOp === "delete" && mode === "bulk") {
    loadDeleteTable();
  }
}

/* ---------- CREATE ---------- */
function addCreateRow() {
  createTable.innerHTML += `
    <tr>
      <td><input class="form-control name"></td>
      <td><input class="form-control email"></td>
      <td>
        <button class="btn btn-sm btn-danger"
                onclick="this.closest('tr').remove()">❌</button>
      </td>
    </tr>`;
}

async function createSingle() {
  clearError();

  const name = cName.value.trim();
  const email = cEmail.value.trim();

  if (!name) return showError("Name is required");
  if (!isValidEmail(email)) return showError("Invalid email");

  await fetch("users/create", {
    method: "POST",
    body: new URLSearchParams({ name, email })
  });

  alert("User created");
  cName.value = cEmail.value = "";
}

async function createBulk() {
  clearError();

  const rows = [...createTable.rows];
  if (rows.length === 0) return showError("Add at least one user");

  const users = rows.map(r => ({
    name: r.querySelector(".name").value.trim(),
    email: r.querySelector(".email").value.trim()
  }));

  for (let u of users) {
    if (!u.name || !isValidEmail(u.email)) {
      return showError("All rows must have valid name & email");
    }
  }

  await fetch("users/bulkCreate", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(users)
  });

  alert("Users created");
  createTable.innerHTML = "";
}

/* ---------- READ ---------- */
async function readSingle() {
  clearError();
  if (!readId.value.trim()) return showError("User ID required");

  const res = await fetch(`users/read?id=${readId.value.trim()}`);
  const text = await res.text();
  alert(text);
}

async function readAll() {
  clearError();
  const res = await fetch("users/readAll");
  const data = await res.json();

  readTable.innerHTML = "";
  data.forEach(u => {
    readTable.innerHTML += `
      <tr>
        <td>${u.id}</td>
        <td>${u.name}</td>
        <td>${u.email}</td>
      </tr>`;
  });
}

/* ---------- UPDATE ---------- */
async function updateSingle() {
  clearError();

  const id = uId.value.trim();
  const name = uName.value.trim();
  const email = uEmail.value.trim();

  if (!id || !name || !isValidEmail(email)) {
    return showError("Valid ID, name and email required");
  }

  await fetch("users/update", {
    method: "PUT",
    body: new URLSearchParams({ id, name, email })
  });

  alert("User updated");
}

async function loadUpdateTable() {
  clearError();

  const res = await fetch("users/readAll");
  const data = await res.json();

  updateTable.innerHTML = "";
  data.forEach(u => {
    updateTable.innerHTML += `
      <tr>
        <td>${u.id}</td>
        <td><input class="form-control name" value="${u.name}"></td>
        <td><input class="form-control email" value="${u.email}"></td>
      </tr>`;
  });
}

async function updateBulk() {
  clearError();

  const users = [...updateTable.rows].map(r => ({
    id: r.cells[0].innerText.trim(),
    name: r.querySelector(".name").value.trim(),
    email: r.querySelector(".email").value.trim()
  }));

  for (let u of users) {
    if (!u.name || !isValidEmail(u.email)) {
      return showError("Invalid data in update table");
    }
  }

  await fetch("users/bulkUpdate", {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(users)
  });

  alert("Users updated");
}

/* ---------- DELETE ---------- */
async function deleteSingle() {
  clearError();
  if (!dId.value.trim()) return showError("User ID required");

  await fetch(`users/delete?id=${dId.value.trim()}`, {
    method: "DELETE"
  });

  alert("User deleted");
}

async function loadDeleteTable() {
  clearError();

  const res = await fetch("users/readAll");
  const data = await res.json();

  deleteTable.innerHTML = "";
  data.forEach(u => {
    deleteTable.innerHTML += `
      <tr>
        <td>
          <input type="checkbox" class="delChk" value="${u.id}">
        </td>
        <td>${u.id}</td>
        <td>${u.name}</td>
        <td>${u.email}</td>
      </tr>`;
  });
}

async function deleteBulk() {
  clearError();

  const ids = [...document.querySelectorAll(".delChk:checked")]
    .map(c => parseInt(c.value));

  if (ids.length === 0) return showError("Select at least one user");

  await fetch("users/bulkDelete", {
    method: "DELETE",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(ids)
  });

  alert("Selected users deleted");
  loadDeleteTable(); // refresh table
}
