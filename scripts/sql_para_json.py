"""Converte o Script_Pokedex.sql nos arquivos JSON que o backend usa pra popular o MongoDB.

Como usar (na raiz do projeto):  python scripts/sql_para_json.py
"""
import json
import re
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
SQL = (RAIZ / "Script_Pokedex.sql").read_text(encoding="utf-8")
DESTINO = RAIZ / "backend/src/main/resources/data"

# Um valor do SQL: número ou texto entre aspas simples ('' é uma aspa dentro do texto)
VALOR = re.compile(r"'((?:[^']|'')*)'|(-?\d+)")


def linhas(tabela):
    """Retorna as linhas do INSERT INTO de uma tabela como listas de valores."""
    bloco = re.search(rf"INSERT INTO {tabela}\s.*?VALUES(.*?);", SQL, re.S).group(1)
    resultado = []
    for linha in re.findall(r"^\s*\((.*)\),?\s*$", bloco, re.M):
        resultado.append([
            int(numero) if numero else texto.replace("''", "'")
            for texto, numero in VALOR.findall(linha)
        ])
    return resultado


def salvar(nome, dados):
    DESTINO.mkdir(parents=True, exist_ok=True)
    texto = ",\n".join("  " + json.dumps(item, ensure_ascii=False) for item in dados)
    (DESTINO / nome).write_text(f"[\n{texto}\n]\n", encoding="utf-8")
    print(f"{nome}: {len(dados)} documentos")


tipos = {id_: nome for id_, nome in linhas("Types")}

# Tabelas de relacionamento viram listas dentro do documento
tipos_do_pokemon = {}
for id_pokemon, id_tipo in linhas("Rel_Pokemon_Type"):
    tipos_do_pokemon.setdefault(id_pokemon, []).append({"id": id_tipo, "name": tipos[id_tipo]})

time_do_treinador = {}
for id_treinador, id_pokemon in linhas("Rel_Trainer_Pokemon"):
    time_do_treinador.setdefault(id_treinador, []).append(id_pokemon)

pokemons = [
    {
        "id": id_,
        "name": nome,
        "stats": {
            "hp": hp,
            "attack": ataque,
            "defense": defesa,
            "specialAttack": ataque_especial,
            "specialDefense": defesa_especial,
            "speed": velocidade,
        },
        "types": tipos_do_pokemon.get(id_, []),
    }
    for id_, nome, hp, ataque, defesa, ataque_especial, defesa_especial, velocidade
    in linhas("Pokemon")
]

treinadores = [
    {"id": id_, "name": nome, "badges": insignias, "pokemonIds": time_do_treinador.get(id_, [])}
    for id_, nome, insignias in linhas("Trainers")
]

salvar("types.json", [{"id": id_, "name": nome} for id_, nome in tipos.items()])
salvar("pokemons.json", pokemons)
salvar("trainers.json", treinadores)
