<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>User CRUD Panel</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">

  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <link rel="stylesheet" href="css/style.css">
</head>

<body class="bg-light">
<div class="container py-4">

  <h2 class="text-center mb-4">User Admin Panel</h2>

  <!-- MAIN OPERATION TABS -->
  <ul class="nav nav-tabs mb-3" id="mainTabs">
    <li class="nav-item">
      <button class="nav-link active" onclick="showOp('create', this)">Create</button>
    </li>
    <li class="nav-item">
      <button class="nav-link" onclick="showOp('read', this)">Read</button>
    </li>
    <li class="nav-item">
      <button class="nav-link" onclick="showOp('update', this)">Update</button>
    </li>
    <li class="nav-item">
      <button class="nav-link" onclick="showOp('delete', this)">Delete</button>
    </li>
  </ul>

  <!-- MODE SELECT -->
  <div class="mb-3">
    <label class="form-label">Mode</label>
    <select id="modeSelect" class="form-select" onchange="toggleMode()">
      <option value="single">Single</option>
      <option value="bulk">Bulk</option>
    </select>
  </div>

  <!-- ERROR BOX -->
  <div id="errorBox" class="alert alert-danger d-none"></div>

  <!-- CREATE -->
  <div id="create" class="op">
    <div class="single">
      <input id="cName" class="form-control mb-2" placeholder="Name">
      <input id="cEmail" class="form-control mb-2" placeholder="Email">
      <button class="btn btn-success" onclick="createSingle()">Create</button>
    </div>

    <div class="bulk d-none">
      <table class="table table-bordered">
        <thead><tr><th>Name</th><th>Email</th><th></th></tr></thead>
        <tbody id="createTable"></tbody>
      </table>
      <button class="btn btn-outline-primary" onclick="addCreateRow()">➕ Add</button>
      <button class="btn btn-success" onclick="createBulk()">Save All</button>
    </div>
  </div>

  <!-- READ -->
  <div id="read" class="op d-none">
    <div class="single">
      <input id="readId" class="form-control mb-2" placeholder="User ID">
      <button class="btn btn-primary" onclick="readSingle()">Read</button>
    </div>

    <div class="bulk d-none">
      <button class="btn btn-primary mb-2" onclick="readAll()">Read All</button>
      <table class="table table-striped">
        <thead><tr><th>ID</th><th>Name</th><th>Email</th></tr></thead>
        <tbody id="readTable"></tbody>
      </table>
    </div>
  </div>

  <!-- UPDATE -->
  <div id="update" class="op d-none">
    <div class="single">
      <input id="uId" class="form-control mb-2" placeholder="ID">
      <input id="uName" class="form-control mb-2" placeholder="Name">
      <input id="uEmail" class="form-control mb-2" placeholder="Email">
      <button class="btn btn-warning" onclick="updateSingle()">Update</button>
    </div>

    <div class="bulk d-none">
      <button class="btn btn-secondary mb-2" onclick="loadUpdateTable()">Load Users</button>
      <table class="table table-bordered">
        <thead><tr><th>ID</th><th>Name</th><th>Email</th></tr></thead>
        <tbody id="updateTable"></tbody>
      </table>
      <button class="btn btn-warning" onclick="updateBulk()">Save Changes</button>
    </div>
  </div>

  <!-- DELETE -->
  <!-- DELETE -->
  <div id="delete" class="op d-none">

    <!-- SINGLE DELETE -->
    <div class="single">
      <input id="dId" class="form-control mb-2" placeholder="User ID">
      <button class="btn btn-danger" onclick="deleteSingle()">Delete</button>
    </div>

    <!-- BULK DELETE -->
    <div class="bulk d-none">
      <button class="btn btn-secondary mb-2" onclick="loadDeleteTable()">
        Load Users
      </button>

      <button class="btn btn-danger mb-2" onclick="deleteBulk()">
        Delete Selected
      </button>

      <table class="table table-bordered">
        <thead>
          <tr>
            <th></th>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
          </tr>
        </thead>
        <tbody id="deleteTable"></tbody>
      </table>
    </div>

  </div>


</div>

<script src="js/script.js"></script>
</body>
</html>
