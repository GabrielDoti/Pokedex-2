const PLACEHOLDER = "/sem-imagem.svg";

export const getSprite = (id) =>
  `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${id}.png`;

export const showPlaceholder = (event) => {
  event.currentTarget.src = PLACEHOLDER;
};
