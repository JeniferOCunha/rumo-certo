import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

const field = (name, label, options = {}) => ({ name, label, ...options });
const required = { required: true, maxLength: 100 };
const levels = [
  ['PRECISO_DESENVOLVER', 'Preciso desenvolver'],
  ['ESTOU_PRATICANDO', 'Estou praticando'],
  ['TENHO_FACILIDADE', 'Tenho facilidade'],
];

const sections = {
  perfil: {
    title: 'Meu perfil', empty: 'Nenhum perfil cadastrado.', path: '/api/rumo-react/perfis',
    single: true, columns: ['nome', 'carreiraDesejada'],
    fields: [
      field('nome', 'Nome', { ...required, maxLength: 80 }),
      field('profissaoAtual', 'Profissão atual', required),
      field('carreiraDesejada', 'Carreira desejada', required),
      field('habilidades', 'Habilidades', { multiline: true, maxLength: 1500 }),
      field('cursosConcluidos', 'Cursos concluídos', { multiline: true, maxLength: 1000 }),
      field('horasSemanais', 'Horas por semana', { type: 'number', min: 1, max: 168, required: true }),
      field('orcamento', 'Orçamento mensal (R$)', { type: 'number', min: 0, step: '0.01', required: true }),
      field('salarioAtual', 'Salário atual (R$)', { type: 'number', min: 0, step: '0.01' }),
      ...[
        ['comunicacao', 'Comunicação'], ['organizacao', 'Organização'],
        ['trabalhoEmEquipe', 'Trabalho em equipe'], ['resolucaoDeProblemas', 'Resolução de problemas'],
        ['adaptacao', 'Adaptação'],
      ].map(([name, label]) => field(name, label, { options: levels })),
    ],
    formValues: item => ({
      ...item, horasSemanais: item.horasDisponiveisPorSemana, orcamento: item.orcamentoDisponivel,
    }),
  },
  cursos: {
    title: 'Cursos', empty: 'Nenhum curso cadastrado.', path: '/cursos',
    columns: ['titulo', 'instituicao', 'area'],
    fields: [
      field('titulo', 'Título', required), field('instituicao', 'Instituição', required),
      field('area', 'Área', required), field('cargaHoraria', 'Carga horária', { type: 'number', min: 1 }),
      field('valor', 'Valor (R$)', { type: 'number', min: 0, step: '0.01' }),
      field('link', 'Link', { type: 'url' }),
    ],
  },
  vagas: {
    title: 'Vagas', empty: 'Nenhuma vaga cadastrada.', path: '/vagas',
    columns: ['titulo', 'empresa', 'area'],
    fields: [
      field('titulo', 'Título', required), field('empresa', 'Empresa', required),
      field('area', 'Área', required), field('localidade', 'Localidade', { maxLength: 100 }),
      field('modalidade', 'Modalidade', { maxLength: 100 }),
      field('requisitos', 'Requisitos', { multiline: true, maxLength: 2000 }),
      field('link', 'Link', { type: 'url' }),
    ],
  },
};

async function request(path, session, method = 'GET', body) {
  const headers = { Accept: 'application/json' };
  if (method !== 'GET') headers[session.header] = session.token;
  if (body) headers['Content-Type'] = 'application/json';
  const response = await fetch(path, { method, headers, body: body && JSON.stringify(body) });
  if (response.redirected || response.status === 401) {
    throw new Error('Entre novamente para usar o painel.');
  }
  if (!response.ok) {
    const messages = {
      400: 'Revise os campos do formulário.',
      403: 'Sua conta não tem permissão para esta operação. Se acabou de entrar, recarregue a página.',
      404: 'O registro não existe mais.',
      409: 'Seu perfil já existe. Recarregue a lista para editar.',
    };
    throw new Error(messages[response.status] ?? 'O servidor não concluiu a operação.');
  }
  return method === 'GET' ? response.json() : undefined;
}

function Navigation({ session, current, select }) {
  return <header><strong>Rumo Certo</strong><nav aria-label="Áreas do painel">
    {Object.entries(sections).filter(([id]) => id === 'perfil' || session.administrador)
      .map(([id, section]) => <button key={id} aria-pressed={current === id}
        onClick={() => select(id)}>{section.title}</button>)}
    <a href="/meu-plano">Meu plano</a>
    <form method="post" action="/logout"><input type="hidden" name="_csrf" value={session.token} />
      <button type="submit">Sair</button></form>
  </nav></header>;
}

function RecordForm({ section, record, save, cancel, busy }) {
  const values = record && section.formValues ? section.formValues(record) : record ?? {};
  function submit(event) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const payload = Object.fromEntries(section.fields.map(({ name, type }) => {
      const value = String(data.get(name)).trim();
      return [name, value === '' ? null : type === 'number' ? Number(value) : value];
    }));
    save(payload);
  }
  return <form className="editor" onSubmit={submit}>
    <h2>{record?.id ? 'Editar registro' : 'Novo registro'}</h2>
    <div className="fields">{section.fields.map(({ name, label, multiline, options, ...attributes }) =>
      <label key={name}>{label}
        {options ? <select name={name} defaultValue={values[name] ?? ''}>
          <option value="">Selecione</option>
          {options.map(([value, text]) => <option key={value} value={value}>{text}</option>)}
        </select> : multiline ? <textarea name={name} defaultValue={values[name] ?? ''} {...attributes} />
          : <input name={name} defaultValue={values[name] ?? ''} {...attributes} />}
      </label>)}</div>
    <div className="actions"><button disabled={busy} type="submit">Salvar</button>
      <button disabled={busy} type="button" onClick={cancel}>Cancelar</button></div>
  </form>;
}

function RecordList({ section, records, edit, remove, busy }) {
  if (!records.length) return <p>{section.empty}</p>;
  return <div className="table"><table><thead><tr>
    {section.columns.map(column => <th key={column}>{section.fields.find(field => field.name === column).label}</th>)}
    <th>Ações</th>
  </tr></thead><tbody>{records.map(record => <tr key={record.id}>
    {section.columns.map(column => <td key={column}>{record[column]}</td>)}
    <td><div className="actions"><button disabled={busy} onClick={() => edit(record)}>Editar</button>
      <button disabled={busy} onClick={() => remove(record)}>Excluir</button></div></td>
  </tr>)}</tbody></table></div>;
}

function CrudPage({ section, session }) {
  const [records, setRecords] = useState(null);
  const [editor, setEditor] = useState(null);
  const [error, setError] = useState('');
  const [status, setStatus] = useState('');
  const [busy, setBusy] = useState(false);
  useEffect(() => {
    let active = true;
    request(section.path, session).then(items => { if (active) setRecords(items); })
      .catch(error => { if (active) setError(error.message); });
    return () => { active = false; };
  }, [section, session]);

  async function change(method, id, payload) {
    setBusy(true);
    setError('');
    setStatus('');
    try {
      await request(id ? section.path + '/' + id : section.path, session, method, payload);
      setEditor(null);
      setStatus(method === 'DELETE' ? 'Registro excluído.' : 'Registro salvo.');
      setRecords(await request(section.path, session));
    } catch (error) {
      setError(error.message);
    } finally {
      setBusy(false);
    }
  }

  return <main><h1>{section.title}</h1>
    {error && <p role="alert">{error}</p>}
    <p role="status">{status}</p>
    {records === null ? !error && <p>Carregando…</p> : <>
      {(!section.single || !records.length) && !editor &&
        <button onClick={() => setEditor({})} disabled={busy}>Novo registro</button>}
      <RecordList section={section} records={records} edit={setEditor} busy={busy}
        remove={record => { if (window.confirm('Excluir este registro?')) change('DELETE', record.id); }} />
    </>}
    {editor && <RecordForm key={editor.id ?? 'new'} section={section} record={editor}
      busy={busy} cancel={() => setEditor(null)}
      save={payload => change(editor.id ? 'PUT' : 'POST', editor.id, payload)} />}
  </main>;
}

function App() {
  const [session, setSession] = useState(null);
  const [error, setError] = useState('');
  const [current, select] = useState('perfil');
  useEffect(() => {
    request('/api/rumo-react/sessao').then(setSession).catch(error => setError(error.message));
  }, []);
  if (error) return <main><p role="alert">{error}</p><a href="/login">Entrar</a></main>;
  if (!session) return <main>Carregando…</main>;
  return <>
    <Navigation session={session} current={current} select={select} />
    <CrudPage key={current} section={sections[current]} session={session} />
  </>;
}

createRoot(document.getElementById('root')).render(<App />);
