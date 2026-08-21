// ../../vite.shared.ts
import {defineConfig, loadEnv} from "file:///C:/project/hk/hk-ui-next/node_modules/vite/dist/node/index.js";
import vue from "file:///C:/project/hk/hk-ui-next/node_modules/@vitejs/plugin-vue/dist/index.mjs";

function toFilePath(fileUrl) {
    const pathname = decodeURIComponent(new URL(".", fileUrl).pathname);
    return pathname.replace(/^\/([A-Za-z]:\/)/, "$1").replace(/\/$/, "");
}

function joinPath(root, path) {
    return `${root.replace(/\/$/, "")}/${path}`;
}

function createWorkspaceViteConfig(appRootUrl, appTitle, port) {
    return defineConfig(({mode}) => {
        const appRoot = toFilePath(appRootUrl);
        const workspaceRoot = toFilePath(new URL("../../", appRootUrl).href);
        const env = loadEnv(mode, workspaceRoot, "");
        return {
            root: appRoot,
            envDir: workspaceRoot,
            base: env.VITE_APP_BASE || "/",
            plugins: [vue()],
            build: {
                outDir: joinPath(appRoot, "dist"),
                emptyOutDir: true
            },
            server: {
                host: "0.0.0.0",
                port,
                proxy: env.VITE_GATEWAY_PROXY_TARGET ? {
                    "/api": {
                        target: env.VITE_GATEWAY_PROXY_TARGET,
                        changeOrigin: true,
                        rewrite: (path) => path.replace(/^\/api/, "")
                    }
                } : void 0
            },
            resolve: {
                alias: {
                    "@": joinPath(appRoot, "src")
                }
            },
            define: {
                __APP_TITLE__: JSON.stringify(appTitle)
            }
        };
    });
}

// vite.config.ts
var __vite_injected_original_import_meta_url = "file:///C:/project/hk/hk-ui-next/apps/system/vite.config.ts";
var vite_config_default = createWorkspaceViteConfig(__vite_injected_original_import_meta_url, "HK System", 9305);
export {
    vite_config_default as default
};
//# sourceMappingURL=data:application/json;base64,ewogICJ2ZXJzaW9uIjogMywKICAic291cmNlcyI6IFsiLi4vLi4vdml0ZS5zaGFyZWQudHMiLCAidml0ZS5jb25maWcudHMiXSwKICAic291cmNlc0NvbnRlbnQiOiBbImNvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9kaXJuYW1lID0gXCJDOlxcXFxwcm9qZWN0XFxcXGhrXFxcXGhrLXVpLW5leHRcIjtjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfZmlsZW5hbWUgPSBcIkM6XFxcXHByb2plY3RcXFxcaGtcXFxcaGstdWktbmV4dFxcXFx2aXRlLnNoYXJlZC50c1wiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9pbXBvcnRfbWV0YV91cmwgPSBcImZpbGU6Ly8vQzovcHJvamVjdC9oay9oay11aS1uZXh0L3ZpdGUuc2hhcmVkLnRzXCI7aW1wb3J0IHtkZWZpbmVDb25maWcsIGxvYWRFbnZ9IGZyb20gJ3ZpdGUnXG5pbXBvcnQgdnVlIGZyb20gJ0B2aXRlanMvcGx1Z2luLXZ1ZSdcblxuZnVuY3Rpb24gdG9GaWxlUGF0aChmaWxlVXJsOiBzdHJpbmcpIHtcbiAgICBjb25zdCBwYXRobmFtZSA9IGRlY29kZVVSSUNvbXBvbmVudChuZXcgVVJMKCcuJywgZmlsZVVybCkucGF0aG5hbWUpXG4gICAgcmV0dXJuIHBhdGhuYW1lLnJlcGxhY2UoL15cXC8oW0EtWmEtel06XFwvKS8sICckMScpLnJlcGxhY2UoL1xcLyQvLCAnJylcbn1cblxuZnVuY3Rpb24gam9pblBhdGgocm9vdDogc3RyaW5nLCBwYXRoOiBzdHJpbmcpIHtcbiAgICByZXR1cm4gYCR7cm9vdC5yZXBsYWNlKC9cXC8kLywgJycpfS8ke3BhdGh9YFxufVxuXG5leHBvcnQgZnVuY3Rpb24gY3JlYXRlV29ya3NwYWNlVml0ZUNvbmZpZyhhcHBSb290VXJsOiBzdHJpbmcsIGFwcFRpdGxlOiBzdHJpbmcsIHBvcnQ6IG51bWJlcikge1xuICAgIHJldHVybiBkZWZpbmVDb25maWcoKHttb2RlfSkgPT4ge1xuICAgICAgICBjb25zdCBhcHBSb290ID0gdG9GaWxlUGF0aChhcHBSb290VXJsKVxuICAgICAgICBjb25zdCB3b3Jrc3BhY2VSb290ID0gdG9GaWxlUGF0aChuZXcgVVJMKCcuLi8uLi8nLCBhcHBSb290VXJsKS5ocmVmKVxuICAgICAgICBjb25zdCBlbnYgPSBsb2FkRW52KG1vZGUsIHdvcmtzcGFjZVJvb3QsICcnKVxuXG4gICAgICAgIHJldHVybiB7XG4gICAgICAgICAgICByb290OiBhcHBSb290LFxuICAgICAgICAgICAgZW52RGlyOiB3b3Jrc3BhY2VSb290LFxuICAgICAgICAgICAgYmFzZTogZW52LlZJVEVfQVBQX0JBU0UgfHwgJy8nLFxuICAgICAgICAgICAgcGx1Z2luczogW3Z1ZSgpXSxcbiAgICAgICAgICAgIGJ1aWxkOiB7XG4gICAgICAgICAgICAgICAgb3V0RGlyOiBqb2luUGF0aChhcHBSb290LCAnZGlzdCcpLFxuICAgICAgICAgICAgICAgIGVtcHR5T3V0RGlyOiB0cnVlXG4gICAgICAgICAgICB9LFxuICAgICAgICAgICAgc2VydmVyOiB7XG4gICAgICAgICAgICAgICAgaG9zdDogJzAuMC4wLjAnLFxuICAgICAgICAgICAgICAgIHBvcnQsXG4gICAgICAgICAgICAgICAgcHJveHk6IGVudi5WSVRFX0dBVEVXQVlfUFJPWFlfVEFSR0VUXG4gICAgICAgICAgICAgICAgICAgID8ge1xuICAgICAgICAgICAgICAgICAgICAgICAgJy9hcGknOiB7XG4gICAgICAgICAgICAgICAgICAgICAgICAgICAgdGFyZ2V0OiBlbnYuVklURV9HQVRFV0FZX1BST1hZX1RBUkdFVCxcbiAgICAgICAgICAgICAgICAgICAgICAgICAgICBjaGFuZ2VPcmlnaW46IHRydWUsXG4gICAgICAgICAgICAgICAgICAgICAgICAgICAgcmV3cml0ZTogcGF0aCA9PiBwYXRoLnJlcGxhY2UoL15cXC9hcGkvLCAnJylcbiAgICAgICAgICAgICAgICAgICAgICAgIH1cbiAgICAgICAgICAgICAgICAgICAgfVxuICAgICAgICAgICAgICAgICAgICA6IHVuZGVmaW5lZFxuICAgICAgICAgICAgfSxcbiAgICAgICAgICAgIHJlc29sdmU6IHtcbiAgICAgICAgICAgICAgICBhbGlhczoge1xuICAgICAgICAgICAgICAgICAgICAnQCc6IGpvaW5QYXRoKGFwcFJvb3QsICdzcmMnKVxuICAgICAgICAgICAgICAgIH1cbiAgICAgICAgICAgIH0sXG4gICAgICAgICAgICBkZWZpbmU6IHtcbiAgICAgICAgICAgICAgICBfX0FQUF9USVRMRV9fOiBKU09OLnN0cmluZ2lmeShhcHBUaXRsZSlcbiAgICAgICAgICAgIH1cbiAgICAgICAgfVxuICAgIH0pXG59XG4iLCAiY29uc3QgX192aXRlX2luamVjdGVkX29yaWdpbmFsX2Rpcm5hbWUgPSBcIkM6XFxcXHByb2plY3RcXFxcaGtcXFxcaGstdWktbmV4dFxcXFxhcHBzXFxcXHN5c3RlbVwiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9maWxlbmFtZSA9IFwiQzpcXFxccHJvamVjdFxcXFxoa1xcXFxoay11aS1uZXh0XFxcXGFwcHNcXFxcc3lzdGVtXFxcXHZpdGUuY29uZmlnLnRzXCI7Y29uc3QgX192aXRlX2luamVjdGVkX29yaWdpbmFsX2ltcG9ydF9tZXRhX3VybCA9IFwiZmlsZTovLy9DOi9wcm9qZWN0L2hrL2hrLXVpLW5leHQvYXBwcy9zeXN0ZW0vdml0ZS5jb25maWcudHNcIjtpbXBvcnQge2NyZWF0ZVdvcmtzcGFjZVZpdGVDb25maWd9IGZyb20gJy4uLy4uL3ZpdGUuc2hhcmVkJ1xyXG5cclxuZXhwb3J0IGRlZmF1bHQgY3JlYXRlV29ya3NwYWNlVml0ZUNvbmZpZyhpbXBvcnQubWV0YS51cmwsICdISyBTeXN0ZW0nLCA5MzA1KVxyXG4iXSwKICAibWFwcGluZ3MiOiAiO0FBQWtRLFNBQVEsY0FBYyxlQUFjO0FBQ3RTLE9BQU8sU0FBUztBQUVoQixTQUFTLFdBQVcsU0FBaUI7QUFDakMsUUFBTSxXQUFXLG1CQUFtQixJQUFJLElBQUksS0FBSyxPQUFPLEVBQUUsUUFBUTtBQUNsRSxTQUFPLFNBQVMsUUFBUSxvQkFBb0IsSUFBSSxFQUFFLFFBQVEsT0FBTyxFQUFFO0FBQ3ZFO0FBRUEsU0FBUyxTQUFTLE1BQWMsTUFBYztBQUMxQyxTQUFPLEdBQUcsS0FBSyxRQUFRLE9BQU8sRUFBRSxDQUFDLElBQUksSUFBSTtBQUM3QztBQUVPLFNBQVMsMEJBQTBCLFlBQW9CLFVBQWtCLE1BQWM7QUFDMUYsU0FBTyxhQUFhLENBQUMsRUFBQyxLQUFJLE1BQU07QUFDNUIsVUFBTSxVQUFVLFdBQVcsVUFBVTtBQUNyQyxVQUFNLGdCQUFnQixXQUFXLElBQUksSUFBSSxVQUFVLFVBQVUsRUFBRSxJQUFJO0FBQ25FLFVBQU0sTUFBTSxRQUFRLE1BQU0sZUFBZSxFQUFFO0FBRTNDLFdBQU87QUFBQSxNQUNILE1BQU07QUFBQSxNQUNOLFFBQVE7QUFBQSxNQUNSLE1BQU0sSUFBSSxpQkFBaUI7QUFBQSxNQUMzQixTQUFTLENBQUMsSUFBSSxDQUFDO0FBQUEsTUFDZixPQUFPO0FBQUEsUUFDSCxRQUFRLFNBQVMsU0FBUyxNQUFNO0FBQUEsUUFDaEMsYUFBYTtBQUFBLE1BQ2pCO0FBQUEsTUFDQSxRQUFRO0FBQUEsUUFDSixNQUFNO0FBQUEsUUFDTjtBQUFBLFFBQ0EsT0FBTyxJQUFJLDRCQUNMO0FBQUEsVUFDRSxRQUFRO0FBQUEsWUFDSixRQUFRLElBQUk7QUFBQSxZQUNaLGNBQWM7QUFBQSxZQUNkLFNBQVMsVUFBUSxLQUFLLFFBQVEsVUFBVSxFQUFFO0FBQUEsVUFDOUM7QUFBQSxRQUNKLElBQ0U7QUFBQSxNQUNWO0FBQUEsTUFDQSxTQUFTO0FBQUEsUUFDTCxPQUFPO0FBQUEsVUFDSCxLQUFLLFNBQVMsU0FBUyxLQUFLO0FBQUEsUUFDaEM7QUFBQSxNQUNKO0FBQUEsTUFDQSxRQUFRO0FBQUEsUUFDSixlQUFlLEtBQUssVUFBVSxRQUFRO0FBQUEsTUFDMUM7QUFBQSxJQUNKO0FBQUEsRUFDSixDQUFDO0FBQ0w7OztBQ2xEMkwsSUFBTSwyQ0FBMkM7QUFFNU8sSUFBTyxzQkFBUSwwQkFBMEIsMENBQWlCLGFBQWEsSUFBSTsiLAogICJuYW1lcyI6IFtdCn0K
