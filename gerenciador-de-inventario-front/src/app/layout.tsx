import type { Metadata, Viewport } from "next";
import { Geist, Geist_Mono } from "next/font/google";

import "./globals.css";
import styles from "./layout.module.css";
import { Navegacao } from "./navegacao";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  title: {
    default: "Gerenciador de Inventário",
    template: "%s — Gerenciador de Inventário",
  },
  description: "O que tem em casa, o que entrou, o que saiu e o que falta comprar.",
};

export const viewport: Viewport = {
  themeColor: "#4F46C8",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="pt-BR" className={`${geistSans.variable} ${geistMono.variable}`}>
      <body>
        <div className={styles.shell}>
          <aside className={styles.barraLateral}>
            <div className={styles.marca}>
              <span className={styles.marcaNome}>Gerenciador de Inventário</span>
              <span className={styles.marcaDetalhe}>inventário doméstico</span>
            </div>
            <Navegacao />
          </aside>
          <main className={styles.principal}>{children}</main>
        </div>
      </body>
    </html>
  );
}
