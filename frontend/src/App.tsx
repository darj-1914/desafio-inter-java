import { FormEvent, useEffect, useMemo, useState } from "react";
import { createTask, deleteTask, listTasks, updateTask } from "./api";
import { Task, TaskStatus, UpdateTaskPayload } from "./types";
import "./styles.css";

const statusLabels: Record<TaskStatus, string> = {
  PENDING: "Pendente",
  IN_PROGRESS: "Em andamento",
  COMPLETED: "Concluido"
};

interface EditFormState {
  title: string;
  description: string;
  status: TaskStatus;
}

function App() {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [editingTaskId, setEditingTaskId] = useState<string | null>(null);
  const [editForm, setEditForm] = useState<EditFormState | null>(null);
  const [busyTaskId, setBusyTaskId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function loadTasks() {
    try {
      setIsLoading(true);
      const result = await listTasks();
      setTasks(result);
      setError(null);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : "Falha ao carregar tarefas.");
    } finally {
      setIsLoading(false);
    }
  }

  useEffect(() => {
    void loadTasks();
  }, []);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setIsSubmitting(true);
      setError(null);
      const createdTask = await createTask({ title, description });
      setTasks((currentTasks) => [createdTask, ...currentTasks]);
      setTitle("");
      setDescription("");
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : "Falha ao criar tarefa.");
    } finally {
      setIsSubmitting(false);
    }
  }

  function startEditing(task: Task) {
    setEditingTaskId(task.id);
    setEditForm({
      title: task.title,
      description: task.description ?? "",
      status: task.status
    });
    setError(null);
  }

  function cancelEditing() {
    setEditingTaskId(null);
    setEditForm(null);
  }

  async function handleUpdate(taskId: string) {
    if (!editForm) {
      return;
    }

    const payload: UpdateTaskPayload = {
      title: editForm.title,
      description: editForm.description,
      status: editForm.status
    };

    try {
      setBusyTaskId(taskId);
      setError(null);
      const updatedTask = await updateTask(taskId, payload);
      setTasks((currentTasks) =>
        currentTasks.map((task) => (task.id === taskId ? updatedTask : task))
      );
      cancelEditing();
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : "Falha ao atualizar tarefa.");
    } finally {
      setBusyTaskId(null);
    }
  }

  async function handleDelete(taskId: string) {
    try {
      setBusyTaskId(taskId);
      setError(null);
      await deleteTask(taskId);
      setTasks((currentTasks) => currentTasks.filter((task) => task.id !== taskId));
      if (editingTaskId === taskId) {
        cancelEditing();
      }
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : "Falha ao remover tarefa.");
    } finally {
      setBusyTaskId(null);
    }
  }

  const summary = useMemo(() => {
    return {
      total: tasks.length,
      pending: tasks.filter((task) => task.status === "PENDING").length,
      inProgress: tasks.filter((task) => task.status === "IN_PROGRESS").length,
      completed: tasks.filter((task) => task.status === "COMPLETED").length
    };
  }, [tasks]);

  return (
    <main className="page">
      <section className="hero">
        <div>
          <p className="eyebrow">Desafio Java Senior</p>
          <h1>Task Manager</h1>
          <p className="subtitle">
            Frontend simples em React + TypeScript integrado com uma API Java em camadas.
          </p>
        </div>

        <div className="summary-grid">
          <article className="summary-card">
            <strong>{summary.total}</strong>
            <span>Total</span>
          </article>
          <article className="summary-card">
            <strong>{summary.pending}</strong>
            <span>Pendentes</span>
          </article>
          <article className="summary-card">
            <strong>{summary.inProgress}</strong>
            <span>Em andamento</span>
          </article>
          <article className="summary-card">
            <strong>{summary.completed}</strong>
            <span>Concluidas</span>
          </article>
        </div>
      </section>

      <section className="content-grid">
        <article className="panel">
          <h2>Nova tarefa</h2>
          <form className="task-form" onSubmit={handleSubmit}>
            <label>
              Titulo
              <input
                value={title}
                onChange={(event) => setTitle(event.target.value)}
                placeholder="Ex.: Revisar arquitetura"
                maxLength={120}
                required
              />
            </label>

            <label>
              Descricao
              <textarea
                value={description}
                onChange={(event) => setDescription(event.target.value)}
                placeholder="Descreva o contexto da tarefa"
                maxLength={500}
                rows={4}
              />
            </label>

            <button type="submit" disabled={isSubmitting}>
              {isSubmitting ? "Salvando..." : "Criar tarefa"}
            </button>
          </form>
        </article>

        <article className="panel">
          <div className="panel-header">
            <h2>Tarefas</h2>
            <button className="ghost-button" onClick={() => void loadTasks()} type="button">
              Atualizar
            </button>
          </div>

          {error ? <p className="feedback error">{error}</p> : null}
          {isLoading ? <p className="feedback">Carregando tarefas...</p> : null}
          {!isLoading && tasks.length === 0 ? <p className="feedback">Nenhuma tarefa cadastrada.</p> : null}

          <div className="task-list">
            {tasks.map((task) => (
              <article className="task-card" key={task.id}>
                {editingTaskId === task.id && editForm ? (
                  <div className="task-editor">
                    <div className="task-card-header">
                      <h3>Editando tarefa</h3>
                      <span className={`status status-${editForm.status.toLowerCase()}`}>
                        {statusLabels[editForm.status]}
                      </span>
                    </div>

                    <label>
                      Titulo
                      <input
                        value={editForm.title}
                        onChange={(event) =>
                          setEditForm((currentForm) =>
                            currentForm
                              ? { ...currentForm, title: event.target.value }
                              : currentForm
                          )
                        }
                        maxLength={120}
                        required
                      />
                    </label>

                    <label>
                      Descricao
                      <textarea
                        value={editForm.description}
                        onChange={(event) =>
                          setEditForm((currentForm) =>
                            currentForm
                              ? { ...currentForm, description: event.target.value }
                              : currentForm
                          )
                        }
                        maxLength={500}
                        rows={4}
                      />
                    </label>

                    <label>
                      Status
                      <select
                        value={editForm.status}
                        onChange={(event) =>
                          setEditForm((currentForm) =>
                            currentForm
                              ? {
                                  ...currentForm,
                                  status: event.target.value as TaskStatus
                                }
                              : currentForm
                          )
                        }
                      >
                        <option value="PENDING">Pendente</option>
                        <option value="IN_PROGRESS">Em andamento</option>
                        <option value="COMPLETED">Concluido</option>
                      </select>
                    </label>

                    <div className="task-card-actions">
                      <button
                        type="button"
                        onClick={() => void handleUpdate(task.id)}
                        disabled={busyTaskId === task.id}
                      >
                        {busyTaskId === task.id ? "Salvando..." : "Salvar"}
                      </button>
                      <button className="ghost-button" type="button" onClick={cancelEditing}>
                        Cancelar
                      </button>
                    </div>
                  </div>
                ) : (
                  <>
                    <div className="task-card-header">
                      <h3>{task.title}</h3>
                      <span className={`status status-${task.status.toLowerCase()}`}>
                        {statusLabels[task.status]}
                      </span>
                    </div>
                    <p>{task.description || "Sem descricao informada."}</p>
                    <small>
                      Criada em {new Date(task.createdAt).toLocaleString("pt-BR")}
                    </small>

                    <div className="task-card-actions">
                      <button
                        type="button"
                        onClick={() => startEditing(task)}
                        disabled={busyTaskId === task.id}
                      >
                        Editar
                      </button>
                      <button
                        className="danger-button"
                        type="button"
                        onClick={() => void handleDelete(task.id)}
                        disabled={busyTaskId === task.id}
                      >
                        {busyTaskId === task.id ? "Removendo..." : "Remover"}
                      </button>
                    </div>
                  </>
                )}
              </article>
            ))}
          </div>
        </article>
      </section>
    </main>
  );
}

export default App;
