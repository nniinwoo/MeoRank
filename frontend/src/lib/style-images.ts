const styleImages: Record<string, string> = {
  "shadow-perm": "/images/hairstyles/shadow-perm.png",
  "layered-cut": "/images/hairstyles/layered-cut.png",
  "build-perm": "/images/hairstyles/build-perm.png",
  "comma-hair": "/images/hairstyles/comma-hair.png",
  "hush-cut": "/images/hairstyles/hush-cut.png",
};

export function getStyleImage(slug: string) {
  return styleImages[slug] ?? styleImages["shadow-perm"];
}
