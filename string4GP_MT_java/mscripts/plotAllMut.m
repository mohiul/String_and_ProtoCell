clear;
fileLoc = 'C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_03_2021\';
results_repl = dlmread(strcat([fileLoc, 'replicator']), '\t');
results_transp = dlmread(strcat([fileLoc, 'transporter']), '\t');
results_transf = dlmread(strcat([fileLoc, 'transformer']), '\t');

results_repl = results_repl(:, 1:1000);
results_repl = 1./(1+results_repl);
m_results_repl = mean(results_repl,1);

results_transp = results_transp(:, 1:1000);
results_transp = 1./(1+results_transp);
m_results_transp = mean(results_transp,1);

results_transf = results_transf(:, 1:1000);
results_transf = 1./(1+results_transf);
m_results_transf = mean(results_transf,1);

indices_repl = 1:1000;
indices_transp = 1:1000;
indices_transf = 1:1000;
plot(indices_repl, m_results_repl,'-' ...
    ,indices_transp, m_results_transp, '-.' ...
    ,indices_transf, m_results_transf, '--');
xlim([-50 1000]);
ylim([-0.05 1.05]);
title('Average Fitness Evolution of Proteins (Mutation only)');
xlabel('Number of Generations');
ylabel('Average Fitness of 50 executions');
%legend('Replicator', 'Transporter');
legend('Replicator', 'Transporter', 'Transformer');

figure;
[max_results_repl, I_results_repl] = max(results_repl, [], 1);
[max_results_transp, I_results_transp] = max(results_transp, [], 1);
[min_results_transf, I_results_transf] = max(results_transf, [], 1);

%plot(indices_repl, results_repl(I_results_repl(end), :), '-' ...
%    , indices_transp, results_transp(I_results_transp(end), :), '-.');
%    , indices_transf, results_transf(I_results_transf(end), :), '--' ...

plot(indices_repl, max_results_repl, '-' ...
    , indices_transp, max_results_transp, '-.' ...
    , indices_transf, results_transf(I_results_transf(end), :), '--');

xlim([-50 1000]);
ylim([-0.05 1.05]);
title('Best Fitness Evolution of Proteins (Mutation only)');
xlabel('Number of Generations');
ylabel('Best Fitness of 50 executions');
legend('Replicator' ... 
    , 'Transporter' ...
    , 'Transformer' );
