const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api";

async function request(path, options = {}) {
  let response;

  try {
    response = await fetch(`${API_URL}${path}`, {
      ...options,
      headers: options.body ? { "Content-Type": "application/json" } : {},
    });
  } catch {
    throw new Error("Não foi possível conectar à API. O backend está rodando?");
  }

  if (!response.ok) {
    const error = await response.json().catch(() => null);
    throw new Error(error?.message ?? `Erro ${response.status} na API`);
  }

  return response.status === 204 ? null : response.json();
}

export const getPokemons = () => request("/pokemons");
export const getPokemon = (id) => request(`/pokemons/${id}`);
export const getTypes = () => request("/types");
export const getTrainers = () => request("/trainers");

export const createPokemon = (pokemon) =>
  request("/pokemons", { method: "POST", body: JSON.stringify(pokemon) });

export const updatePokemon = (id, pokemon) =>
  request(`/pokemons/${id}`, { method: "PUT", body: JSON.stringify(pokemon) });

export const deletePokemon = (id) =>
  request(`/pokemons/${id}`, { method: "DELETE" });
