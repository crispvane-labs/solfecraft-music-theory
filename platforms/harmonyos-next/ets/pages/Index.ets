// Solfecraft: Music Theory — HarmonyOS NEXT Main Page Contract
import { UniversalSnippetVaultBridge } from '../../UniversalSnippetVaultBridge';

export function loadStarterVaultSummary(): string {
  const starters = UniversalSnippetVaultBridge.starterSnippets();
  const rootHex = UniversalSnippetVaultBridge.computeMerkleRootHex(starters);
  return `${UniversalSnippetVaultBridge.FORMAT_VERSION} root=${rootHex}`;
}
