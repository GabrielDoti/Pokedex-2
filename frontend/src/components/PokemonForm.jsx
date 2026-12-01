import { useState } from "react";

const STATS = [
  ["hp", "HP"],
  ["attack", "Ataque"],
  ["defense", "Defesa"],
  ["specialAttack", "Ataque especial"],
  ["specialDefense", "Defesa especial"],
  ["speed", "Velocidade"],
];

export function PokemonForm({ pokemon, types, onSave, onClose }) {
  const isEditing = Boolean(pokemon);

  const [form, setForm] = useState(() => ({
    id: pokemon?.id ?? "",
    name: pokemon?.name ?? "",
    type1: pokemon?.types?.[0]?.name ?? "",
    type2: pokemon?.types?.[1]?.name ?? "",
    ...Object.fromEntries(
      STATS.map(([key]) => [key, pokemon?.stats?.[key] ?? 50])
    ),
  }));
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  const options = types.filter((type) => type.name !== "Typeless");

  const handleChange = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setSaving(true);

    const payload = {
      id: form.id === "" ? null : Number(form.id),
      name: form.name.trim(),
      stats: Object.fromEntries(
        STATS.map(([key]) => [key, Number(form[key])])
      ),
      types: [...new Set([form.type1, form.type2].filter(Boolean))].map(
        (name) => ({ name })
      ),
    };

    try {
      await onSave(payload);
    } catch (requestError) {
      setError(requestError.message);
      setSaving(false);
    }
  };

  return (
    <div className="modal-backdrop">
      <section
        className="details-modal"
        role="dialog"
        aria-modal="true"
        aria-label={isEditing ? "Editar Pokémon" : "Cadastrar Pokémon"}
      >
        <button
          type="button"
          className="close-button"
          onClick={onClose}
          aria-label="Fechar formulário"
        >
          ✕
        </button>

        <h2>{isEditing ? "Editar Pokémon" : "Novo Pokémon"}</h2>

        <form className="pokemon-form" onSubmit={handleSubmit}>
          <label>
            Número
            <input
              type="number"
              name="id"
              min="1"
              placeholder="Automático"
              value={form.id}
              onChange={handleChange}
              disabled={isEditing}
            />
          </label>

          <label>
            Nome
            <input
              type="text"
              name="name"
              maxLength="40"
              required
              value={form.name}
              onChange={handleChange}
            />
          </label>

          <label>
            Tipo principal
            <select
              name="type1"
              required
              value={form.type1}
              onChange={handleChange}
            >
              <option value="">Selecione</option>
              {options.map((type) => (
                <option key={type.id} value={type.name}>
                  {type.name}
                </option>
              ))}
            </select>
          </label>

          <label>
            Segundo tipo
            <select name="type2" value={form.type2} onChange={handleChange}>
              <option value="">Nenhum</option>
              {options.map((type) => (
                <option key={type.id} value={type.name}>
                  {type.name}
                </option>
              ))}
            </select>
          </label>

          {STATS.map(([key, label]) => (
            <label key={key}>
              {label}
              <input
                type="number"
                name={key}
                min="1"
                max="255"
                required
                value={form[key]}
                onChange={handleChange}
              />
            </label>
          ))}

          {error && (
            <p className="form-error" role="alert">
              {error}
            </p>
          )}

          <div className="form-actions">
            <button type="button" className="action-button" onClick={onClose}>
              Cancelar
            </button>
            <button
              type="submit"
              className="action-button primary"
              disabled={saving}
            >
              {saving ? "Salvando..." : "Salvar"}
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}
