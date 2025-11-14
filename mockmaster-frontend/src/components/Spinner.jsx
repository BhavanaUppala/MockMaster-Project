export default function Spinner({ small=false }) {
  const style = { width: small ? 14 : 20, height: small ? 14 : 20 };
  return <span className="spinner" style={style} aria-hidden="true" />;
}
