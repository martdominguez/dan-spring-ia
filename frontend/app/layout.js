import "./globals.css";
import { AppShell } from "@/components/layout/app-shell";

export const metadata = {
  title: "Book Library",
  description: "Frontend for the Book Library catalog service",
};

export default function RootLayout({ children }) {
  return (
    <html
      lang="en"
      className="h-full antialiased"
    >
      <body className="min-h-full">
        <AppShell>{children}</AppShell>
      </body>
    </html>
  );
}
