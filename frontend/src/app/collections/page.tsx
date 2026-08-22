import { CollectionDashboard } from "@/components/collection-dashboard";
import { Header } from "@/components/header";
import { fetchNaverCollectionInspection } from "@/lib/api";

export const dynamic = "force-dynamic";

export default async function CollectionsPage() {
  const data = await fetchNaverCollectionInspection();

  return (
    <main className="collection-page">
      <Header />
      <CollectionDashboard data={data} />
    </main>
  );
}
