import { BookOpen, Bot, Building2, ChartNoAxesCombined, LibraryBig, Settings, Tags, Upload, UsersRound } from "lucide-react";

export const navItems = [
  { href: "/dashboard", label: "Dashboard", icon: ChartNoAxesCombined },
  { href: "/books", label: "Books", icon: BookOpen },
  { href: "/import", label: "Import", icon: Upload },
  { href: "/authors", label: "Authors", icon: UsersRound },
  { href: "/publishers", label: "Publishers", icon: Building2 },
  { href: "/categories", label: "Categories", icon: LibraryBig },
  { href: "/tags", label: "Tags", icon: Tags },
  { href: "/assistant", label: "Assistant", icon: Bot },
  { href: "/settings", label: "Settings", icon: Settings },
];
