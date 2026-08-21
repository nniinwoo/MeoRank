import { notFound } from "next/navigation";
import { Header } from "@/components/header";
import { StyleDetailView } from "@/components/style-detail";
import { ApiResponseError, fetchStyleBySlug } from "@/lib/api";

async function getStyleOrNotFound(slug: string) {
  try {
    return await fetchStyleBySlug(slug);
  } catch (error) {
    if (error instanceof ApiResponseError && error.status === 404) {
      notFound();
    }

    throw error;
  }
}

export default async function StyleDetailPage({
  params,
}: {
  params: Promise<{ slug: string }>;
}) {
  const { slug } = await params;
  const style = await getStyleOrNotFound(slug);

  return (
    <main className="detail-page">
      <Header />
      <StyleDetailView style={style} />
    </main>
  );
}
