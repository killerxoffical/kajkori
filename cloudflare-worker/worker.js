/**
 * Kaj Kori — Single-File Cloudflare Worker (Paste directly into Cloudflare Dashboard -> Edit code)
 *
 * Required Bindings (already configured in your Worker Settings):
 * - D1 Database binding: `d1` (kajkori)
 * - R2 Bucket binding:   `r2` (kajkori)
 */

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Authorization",
};

const DEFAULT_VERSION_JSON = {
  maintenanceMode: false,
  maintenanceTitle: "We'll be right back",
  maintenanceMessage:
    "We're performing scheduled server upgrades to keep Kaj Kori fast and reliable.",
  maintenanceEta: "Back in ~30 min",
  latestVersionCode: 8,
  latestVersionName: "1.7.0",
  forceUpdate: false,
  apkDownloadUrl: "https://github.com/killerxoffical/kajkori/releases/latest/download/KajKori-latest.apk",
  releaseNotes:
    "• Full Stitch Design System UI & 3D illustrations\n• Real in-app APK auto-updater\n• Official Kaj Kori logo & notification icon",
};

function jsonResponse(data, status = 200) {
  return new Response(JSON.stringify(data, null, 2), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      ...CORS_HEADERS,
    },
  });
}

async function ensureD1Tables(d1) {
  if (!d1) return;
  await d1
    .prepare(
      `CREATE TABLE IF NOT EXISTS proof_uploads (
        id TEXT PRIMARY KEY,
        r2_key TEXT NOT NULL,
        content_type TEXT NOT NULL,
        size_bytes INTEGER NOT NULL,
        created_at INTEGER NOT NULL
      )`
    )
    .run();
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    const url = new URL(request.url);
    const path = url.pathname;

    try {
      // 0. Serve Admin Panel HTML from GitHub (GET /admin)
      if (request.method === "GET" && (path === "/admin" || path === "/admin/")) {
        const res = await fetch(
          "https://raw.githubusercontent.com/killerxoffical/kajkori/main/admin-panel/index.html",
          { cf: { cacheTtl: 60 } }
        );
        if (!res.ok) {
          return jsonResponse({ error: "Failed to load admin panel." }, 502);
        }
        return new Response(await res.text(), {
          status: 200,
          headers: {
            "Content-Type": "text/html; charset=utf-8",
            "Cache-Control": "no-store",
          },
        });
      }

      // 1. Health Check (GET / or GET /health)
      if (request.method === "GET" && (path === "/" || path === "/health")) {
        let d1Ok = false;
        if (env.d1) {
          await env.d1.prepare("SELECT 1").first();
          d1Ok = true;
        }
        return jsonResponse({
          ok: true,
          service: "Kaj Kori Cloudflare Worker",
          bindings: {
            d1: d1Ok,
            r2: Boolean(env.r2),
          },
          endpoints: [
            "GET /version.json",
            "GET /KajKori-latest.apk",
            "POST /upload",
            "GET /proofs/<filename>",
          ],
        });
      }

      // 2. Remote Config & In-App Update Check (GET /version.json)
      if (request.method === "GET" && path === "/version.json") {
        if (env.r2) {
          const obj = await env.r2.get("version.json");
          if (obj) {
            const text = await obj.text();
            return new Response(text, {
              status: 200,
              headers: {
                "Content-Type": "application/json; charset=utf-8",
                "Cache-Control": "no-store",
                ...CORS_HEADERS,
              },
            });
          }
        }
        return jsonResponse(DEFAULT_VERSION_JSON);
      }

      // 3. Serve APK from R2 (GET /KajKori-latest.apk or /apk/<name>.apk)
      if (
        request.method === "GET" &&
        (path === "/KajKori-latest.apk" || path.startsWith("/apk/"))
      ) {
        if (!env.r2) {
          return jsonResponse({ error: "R2 binding 'r2' is not configured." }, 500);
        }
        const key = path === "/KajKori-latest.apk" ? "KajKori-latest.apk" : path.slice(1);
        const obj = await env.r2.get(key);
        if (!obj) {
          return jsonResponse(
            { error: `APK '${key}' not found in R2 bucket 'kajkori'.` },
            404
          );
        }
        const headers = new Headers(CORS_HEADERS);
        headers.set("Content-Type", "application/vnd.android.package-archive");
        headers.set("Content-Length", String(obj.size));
        headers.set(
          "Content-Disposition",
          `attachment; filename="${key.split("/").pop()}"`
        );
        return new Response(obj.body, { status: 200, headers });
      }

      // 4. Upload Proof Screenshot to R2 + log in D1 (POST /upload)
      if (request.method === "POST" && path === "/upload") {
        if (!env.r2) {
          return jsonResponse({ error: "R2 binding 'r2' is not configured." }, 500);
        }

        let fileBytes;
        let contentType = "image/jpeg";
        const reqType = request.headers.get("content-type") || "";

        if (reqType.includes("multipart/form-data")) {
          const form = await request.formData();
          const file = form.get("file");
          if (!file || typeof file === "string") {
            return jsonResponse({ error: "Missing 'file' field." }, 400);
          }
          contentType = file.type || "image/jpeg";
          fileBytes = await file.arrayBuffer();
        } else {
          contentType = reqType || "image/jpeg";
          fileBytes = await request.arrayBuffer();
        }

        if (!fileBytes || fileBytes.byteLength === 0) {
          return jsonResponse({ error: "Empty upload payload." }, 400);
        }
        if (fileBytes.byteLength > 5 * 1024 * 1024) {
          return jsonResponse({ error: "File too large (max 5 MB)." }, 413);
        }

        const ext = contentType.includes("png") ? "png" : "jpg";
        const id = `${Date.now()}_${crypto.randomUUID().slice(0, 8)}`;
        const key = `proofs/${id}.${ext}`;

        await env.r2.put(key, fileBytes, {
          httpMetadata: { contentType },
        });

        if (env.d1) {
          await ensureD1Tables(env.d1);
          await env.d1
            .prepare(
              "INSERT INTO proof_uploads (id, r2_key, content_type, size_bytes, created_at) VALUES (?, ?, ?, ?, ?)"
            )
            .bind(id, key, contentType, fileBytes.byteLength, Date.now())
            .run();
        }

        const publicUrl = `${url.origin}/${key}`;
        return jsonResponse({
          ok: true,
          key,
          url: publicUrl,
          secure_url: publicUrl,
        });
      }

      // 5. Serve Proof Screenshot from R2 (GET /proofs/<filename>)
      if (request.method === "GET" && path.startsWith("/proofs/")) {
        if (!env.r2) {
          return jsonResponse({ error: "R2 binding 'r2' is not configured." }, 500);
        }
        const key = path.slice(1);
        const obj = await env.r2.get(key);
        if (!obj) {
          return jsonResponse({ error: "Image not found." }, 404);
        }
        const headers = new Headers(CORS_HEADERS);
        headers.set(
          "Content-Type",
          obj.httpMetadata?.contentType || "image/jpeg"
        );
        headers.set("Cache-Control", "public, max-age=31536000, immutable");
        return new Response(obj.body, { status: 200, headers });
      }

      // 6. Optional: Update version.json in R2 (PUT /admin/version)
      if (request.method === "PUT" && path === "/admin/version") {
        if (env.ADMIN_SECRET) {
          const auth = request.headers.get("Authorization") || "";
          if (auth !== `Bearer ${env.ADMIN_SECRET}`) {
            return jsonResponse({ error: "Unauthorized" }, 401);
          }
        }
        if (!env.r2) {
          return jsonResponse({ error: "R2 binding 'r2' is not configured." }, 500);
        }
        const bodyText = await request.text();
        JSON.parse(bodyText); // validate JSON
        await env.r2.put("version.json", bodyText, {
          httpMetadata: { contentType: "application/json" },
        });
        return jsonResponse({ ok: true, message: "version.json updated in R2." });
      }

      return jsonResponse({ error: "Not found" }, 404);
    } catch (err) {
      return jsonResponse(
        { error: err?.message || "Internal Worker Error" },
        500
      );
    }
  },
};
