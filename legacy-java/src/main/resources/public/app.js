const form = document.getElementById("property-form");
const idInput = document.getElementById("property-id");
const descriptionInput = document.getElementById("property-description");
const valueInput = document.getElementById("property-value");
const body = document.getElementById("properties-body");
const message = document.getElementById("message");
const cancelEdit = document.getElementById("cancel-edit");

let editingId = null;

async function request(url, options) {
  const response = await fetch(url, options);
  let data = null;
  if (response.status !== 204) {
    data = await response.json();
  }
  if (!response.ok) {
    throw new Error(data && data.error ? data.error : `Помилка ${response.status}`);
  }
  return data;
}

async function loadProperties() {
  try {
    message.textContent = "";
    const properties = await request("/api/propertyinsurance");
    body.replaceChildren();
    if (properties.length === 0) {
      const row = document.createElement("tr");
      const cell = document.createElement("td");
      cell.colSpan = 4;
      cell.className = "empty";
      cell.textContent = "Немає майна для відображення.";
      row.appendChild(cell);
      body.appendChild(row);
      return;
    }
    for (const property of properties) {
      const row = document.createElement("tr");
      row.append(
        makeCell(property.id),
        makeCell(property.description),
        makeCell(property.declaredValue)
      );
      const actions = document.createElement("td");
      actions.className = "actions";
      const edit = document.createElement("button");
      edit.type = "button";
      edit.textContent = "Виправити";
      edit.addEventListener("click", () => startEdit(property));
      const remove = document.createElement("button");
      remove.type = "button";
      remove.textContent = "Видалити";
      remove.addEventListener("click", () => deleteProperty(property.id));
      actions.append(edit, remove);
      row.appendChild(actions);
      body.appendChild(row);
    }
  } catch (error) {
    message.textContent = error.message;
  }
}

function makeCell(text) {
  const cell = document.createElement("td");
  cell.textContent = text;
  return cell;
}

function startEdit(property) {
  editingId = property.id;
  idInput.value = property.id;
  idInput.readOnly = true;
  descriptionInput.value = property.description;
  valueInput.value = property.declaredValue;
  cancelEdit.hidden = false;
  descriptionInput.focus();
}

function resetForm() {
  editingId = null;
  form.reset();
  idInput.readOnly = false;
  cancelEdit.hidden = true;
}

cancelEdit.addEventListener("click", resetForm);

form.addEventListener("submit", async event => {
  event.preventDefault();
  const payload = {
    description: descriptionInput.value,
    declaredValue: Number(valueInput.value)
  };
  try {
    if (editingId) {
      await request(`/api/propertyinsurance/${encodeURIComponent(editingId)}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      message.textContent = "Майно виправлено.";
    } else {
      await request("/api/propertyinsurance", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ id: idInput.value, ...payload })
      });
      message.textContent = "Майно додано.";
    }
    resetForm();
    await loadProperties();
  } catch (error) {
    message.textContent = error.message;
  }
});

async function deleteProperty(id) {
  try {
    await request(`/api/propertyinsurance/${encodeURIComponent(id)}`, {
      method: "DELETE"
    });
    message.textContent = "Майно видалено.";
    await loadProperties();
  } catch (error) {
    message.textContent = error.message;
  }
}

loadProperties();
