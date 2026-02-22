-- Seed sources
INSERT INTO sources (name, base_url, active) VALUES ('hackernews', 'https://news.ycombinator.com', true) ON CONFLICT (name) DO NOTHING;
INSERT INTO sources (name, base_url, active) VALUES ('producthunt', 'https://www.producthunt.com', true) ON CONFLICT (name) DO NOTHING;
INSERT INTO sources (name, base_url, active) VALUES ('indiehackers', 'https://www.indiehackers.com', true) ON CONFLICT (name) DO NOTHING;

-- Seed categories
INSERT INTO categories (name, slug) VALUES ('AI', 'ai') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('SaaS', 'saas') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Developer Tools', 'developer-tools') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Productivity', 'productivity') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Marketing', 'marketing') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Finance', 'finance') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Health', 'health') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Education', 'education') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Social', 'social') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, slug) VALUES ('Other', 'other') ON CONFLICT (name) DO NOTHING;
