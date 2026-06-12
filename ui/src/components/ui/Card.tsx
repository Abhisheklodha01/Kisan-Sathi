import type { ReactNode } from "react";

type CardProps = {
  children: ReactNode;
  className?: string;
  hover?: boolean;
  onClick?: () => void;
};

export function Card({ children, className = "", hover, onClick }: CardProps) {
  return (
    <div
      onClick={onClick}
      className={`rounded-2xl border border-border-light bg-card-light p-5 shadow-sm dark:border-border-dark dark:bg-card-dark ${hover ? "cursor-pointer transition-all duration-200 hover:-translate-y-0.5 hover:border-brand-300 hover:shadow-md dark:hover:border-brand-700" : ""} ${className}`}
    >
      {children}
    </div>
  );
}
