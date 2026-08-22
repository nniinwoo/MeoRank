import { CollectionDashboard } from "@/components/collection-dashboard";
import { Header } from "@/components/header";
import { KeywordInspectionPanel } from "@/components/keyword-inspection-panel";
import { fetchNaverCollectionInspection } from "@/lib/api";
import { fetchKeywordCollectionInspection } from "@/lib/keyword-api";

export const dynamic = "force-dynamic";

export default async function CollectionsPage() {
  const [data, keywordData] = await Promise.all([
    fetchNaverCollectionInspection(),
    fetchKeywordCollectionInspection(),
  ]);

  return (
    <main className="collection-page">
      <Header />
      <KeywordInspectionPanel data={keywordData} />
      <CollectionDashboard data={data} />
    </main>
  );
}
