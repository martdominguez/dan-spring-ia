import { AssistantWorkspace } from "@/components/ai/assistant-workspace";
import { PageHeader } from "@/components/common/page-header";

export default function AssistantPage() {
  return (
    <>
      <PageHeader title="Assistant" description="Streaming AI SDK chat with tools backed by the intelligence service." />
      <AssistantWorkspace />
    </>
  );
}
