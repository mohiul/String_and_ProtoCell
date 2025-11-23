clear;

results_repl = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_2022_09_04\replicator\', 'replicator']), '\t');
results_transl = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_2022_09_04\translator\', 'translator']), '\t');

results_repl = results_repl(:, 1:12500);
results_repl = 1 - results_repl./results_repl(:,1);
m_results_repl = mean(results_repl,1);

results_transl = results_transl(:, 1:11372);
results_transl = 1 - results_transl./results_transl(:,1);
m_results_transl = mean(results_transl,1);

indices_repl = 1:12500;
indices_transl = 1:11372;

plot(indices_repl, m_results_repl, '-', ...
    indices_transl, m_results_transl, '--');
ylim([-0.05 1.05]);
%xlim([-50 10000]);
title('Average Fitness Evolution of Ribozymes');
xlabel('Number of Generations');
ylabel('Average Fitness of 30 executions');
legend('Replicator', 'Translator');

figure;
[min_results_repl, I_results_repl] = max(results_repl, [], 1);
[min_results_transl, I_results_transl] = max(results_transl, [], 1);

plot(indices_repl, results_repl(I_results_repl(end), :), '-', ...
    indices_transl, results_transl(I_results_transl(end), :), '--');

ylim([-0.05 1.05]);
%xlim([-50 10000]);
title('Best Fitness Evolution of Ribozymes');
xlabel('Number of Generations');
ylabel('Best Fitness of 30 executions');
%legend('Mass Transporter', 'Information Transporter', 'Transformer', 'Replicator', 'Translator');
legend('Replicator', 'Translator');
